import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, createRun, getRun, listBatches } from './client'

afterEach(() => { vi.unstubAllGlobals(); vi.restoreAllMocks() })

describe('API client', () => {
  it('sends the bearer token and correctly encodes run IDs', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('{}', { status: 200 }))
    vi.stubGlobal('fetch', fetchMock)
    await getRun('token-a', 'id/with space')
    expect(fetchMock).toHaveBeenCalledWith('/api/reconciliation-runs/id%2Fwith%20space', {
      headers: { Authorization: 'Bearer token-a' },
    })
  })

  it('surfaces the API error status and message', async () => {
    const warning = vi.spyOn(console, 'warn').mockImplementation(() => {})
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(
      JSON.stringify({ error: 'Duplicate payment references in batch' }),
      { status: 422, headers: { 'Content-Type': 'application/json' } },
    )))
    await expect(createRun('token-a', 'batch-duplicates')).rejects.toMatchObject({
      status: 422, message: 'Duplicate payment references in batch',
    })
    expect(warning).toHaveBeenCalledWith('Reconciliation API request failed', { operation: 'createRun', status: 422 })
  })

  it('reports an invalid error payload as an HTTP error', async () => {
    vi.spyOn(console, 'warn').mockImplementation(() => {})
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('{',
      { status: 500, headers: { 'Content-Type': 'application/json' } },
    )))
    await expect(listBatches('token-a')).rejects.toEqual(new ApiError(500, 'Server returned an invalid error response.'))
  })
})

import { describe, expect, it, vi, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import App from './App'
import * as api from './api/client'

afterEach(() => vi.restoreAllMocks())

describe('reconciliation workspace', () => {
  it('validates an empty token and focuses the field', async () => {
    const user = userEvent.setup()
    render(<App />)
    await user.click(screen.getByRole('button', { name: /enter workspace/i }))
    expect(screen.getByRole('alert')).toHaveTextContent('Enter your workshop token')
    expect(screen.getByLabelText('Workshop token')).toHaveFocus()
  })

  it('does not present a successful run after a duplicate batch error', async () => {
    const user = userEvent.setup()
    vi.spyOn(api, 'listBatches').mockResolvedValue([{ id: 'batch-duplicates', merchantRecordCount: 2, providerRecordCount: 2 }])
    vi.spyOn(api, 'createRun').mockRejectedValue(new api.ApiError(422, 'Duplicate payment references in batch'))
    render(<App />)
    await user.type(screen.getByLabelText('Workshop token'), 'token')
    await user.click(screen.getByRole('button', { name: /enter workspace/i }))
    await user.click(await screen.findByRole('button', { name: /run reconciliation/i }))
    expect(await screen.findByRole('alert')).toHaveTextContent('No run was created')
    expect(screen.queryByText('COMPLETED')).not.toBeInTheDocument()
    expect(screen.getByText('No results yet')).toBeInTheDocument()
  })

  it('clears merchant data when signing out', async () => {
    const user = userEvent.setup()
    vi.spyOn(api, 'listBatches').mockResolvedValue([{ id: 'batch-a', merchantRecordCount: 4, providerRecordCount: 4 }])
    render(<App />)
    await user.type(screen.getByLabelText('Workshop token'), 'token')
    await user.click(screen.getByRole('button', { name: /enter workspace/i }))
    await screen.findByText('batch-a')
    await user.click(screen.getByRole('button', { name: /sign out/i }))
    expect(screen.queryByText('batch-a')).not.toBeInTheDocument()
    expect(screen.getByLabelText('Workshop token')).toHaveValue('')
  })
})

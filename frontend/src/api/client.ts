export type Status = 'MATCHED' | 'AMOUNT_MISMATCH' | 'CURRENCY_MISMATCH' | 'MISSING_PROVIDER' | 'MISSING_MERCHANT'
export interface Batch { id: string; merchantRecordCount: number; providerRecordCount: number }
export interface PaymentRecord { paymentReference: string; currency: string; amountMinor: number }
export interface Result { paymentReference: string; status: Status; merchantRecord: PaymentRecord | null; providerRecord: PaymentRecord | null }
export interface Run {
  id: string
  batchId: string
  summary: { total: number; matched: number; amountMismatch: number; currencyMismatch: number; missingProvider: number; missingMerchant: number }
  results: Result[]
}

export class ApiError extends Error {
  status: number
  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

type Operation = 'listBatches' | 'createRun' | 'getRun'

function logFailure(operation: Operation, status: number | null) {
  console.warn('Reconciliation API request failed', { operation, status })
}

async function request<T>(operation: Operation, token: string, path: string, options: RequestInit = {}): Promise<T> {
  let response: Response
  try {
    response = await fetch(path, {
      ...options,
      headers: { Authorization: `Bearer ${token}`, ...options.headers },
    })
  } catch (error) {
    logFailure(operation, null)
    throw error
  }
  if (!response.ok) {
    logFailure(operation, response.status)
    let message = response.statusText || 'Request failed'
    if (response.headers.get('content-type')?.includes('application/json')) {
      let body: unknown
      try {
        body = await response.json()
      } catch {
        throw new ApiError(response.status, 'Server returned an invalid error response.')
      }
      if (typeof body === 'object' && body !== null && 'error' in body && typeof body.error === 'string') {
        message = body.error
      }
    }
    throw new ApiError(response.status, message)
  }
  return response.json() as Promise<T>
}

export const listBatches = (token: string) => request<Batch[]>('listBatches', token, '/api/batches')
export const createRun = (token: string, batchId: string) => request<Run>('createRun', token, '/api/reconciliation-runs', {
  method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ batchId }),
})
export const getRun = (token: string, id: string) => request<Run>('getRun', token, `/api/reconciliation-runs/${encodeURIComponent(id)}`)

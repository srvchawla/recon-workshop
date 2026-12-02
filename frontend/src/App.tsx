import { useRef, useState } from 'react'
import type { FormEvent } from 'react'
import {
  Activity, AlertCircle, ArrowDownUp, ArrowRight, Check, CheckCircle2,
  ChevronDown, ChevronRight, CircleHelp, Eye, EyeOff, FileStack, Fingerprint,
  Layers3, LoaderCircle, LockKeyhole, LogOut, Play, ShieldCheck, Sparkles,
} from 'lucide-react'
import { ApiError, createRun, getRun, listBatches } from './api/client'
import type { Batch, PaymentRecord, Result, Run, Status } from './api/client'
import './App.css'

const statusInfo: Record<Status, { label: string; tone: string }> = {
  MATCHED: { label: 'Matched', tone: 'matched' },
  AMOUNT_MISMATCH: { label: 'Amount mismatch', tone: 'amount' },
  CURRENCY_MISMATCH: { label: 'Currency mismatch', tone: 'currency' },
  MISSING_PROVIDER: { label: 'Missing provider', tone: 'missing' },
  MISSING_MERCHANT: { label: 'Missing merchant', tone: 'missing' },
}

type Filter = 'ALL' | 'ISSUES' | Status

function displayAmount(record: PaymentRecord | null) {
  if (!record) return '—'
  const formatter = new Intl.NumberFormat('en-US', {
    style: 'currency', currency: record.currency,
  })
  const digits = formatter.resolvedOptions().maximumFractionDigits
  if (digits === undefined) throw new Error('Currency formatter did not provide fraction digits.')
  return formatter.format(record.amountMinor / 10 ** digits)
}

function messageFor(error: unknown, action: 'signin' | 'run' | 'open') {
  if (error instanceof ApiError) {
    if (error.status === 401) return 'Your token is invalid or has expired. Please sign in again.'
    if (error.status === 422) return 'This batch has duplicate payment references. No run was created.'
    if (error.status === 404) return action === 'open'
      ? 'Run not found. It may not exist or belong to this merchant.'
      : 'Batch not found. Refresh the page and select an available batch.'
    return `Request failed (${error.status}): ${error.message}`
  }
  return action === 'run'
    ? 'Could not reach the server. The run may have been created; check before trying again.'
    : 'Could not reach the server. Check that the backend is running and try again.'
}

function Brand() {
  return <a className="brand" href="/" aria-label="Recon Studio home">
    <span className="brand-mark"><ArrowDownUp size={19} strokeWidth={2.5} /></span>
    <span>recon<span className="brand-dot">.</span></span>
    <span className="brand-product">STUDIO</span>
  </a>
}

function StatusBadge({ status }: { status: Status }) {
  const info = statusInfo[status]
  return <span className={`status-badge ${info.tone}`}>
    {status === 'MATCHED' ? <Check size={13} /> : <AlertCircle size={13} />}
    {info.label}
  </span>
}

function RecordValue({ record }: { record: PaymentRecord | null }) {
  return record
    ? <span className="money">{displayAmount(record)} <span>{record.currency}</span></span>
    : <span className="muted">Not found</span>
}

function ResultsRow({ result }: { result: Result }) {
  const [expanded, setExpanded] = useState(false)
  return <>
    <tr>
      <td><button className="expand-button" type="button" onClick={() => setExpanded(!expanded)}
        aria-expanded={expanded} aria-label={`${expanded ? 'Collapse' : 'Expand'} ${result.paymentReference}`}>
        {expanded ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
      </button><span className="reference">{result.paymentReference}</span></td>
      <td><StatusBadge status={result.status} /></td>
      <td><RecordValue record={result.merchantRecord} /></td>
      <td><RecordValue record={result.providerRecord} /></td>
    </tr>
    {expanded && <tr className="detail-row"><td colSpan={4}>
      <div className="detail-content">
        <div className={result.status === 'AMOUNT_MISMATCH' || result.status === 'CURRENCY_MISMATCH' ? 'detail-difference' : ''}>
          <span className="eyebrow">MERCHANT RECORD</span><strong><RecordValue record={result.merchantRecord} /></strong>
        </div>
        <ArrowRight size={16} aria-hidden="true" />
        <div className={result.status === 'AMOUNT_MISMATCH' || result.status === 'CURRENCY_MISMATCH' ? 'detail-difference' : ''}>
          <span className="eyebrow">PROVIDER RECORD</span><strong><RecordValue record={result.providerRecord} /></strong>
        </div>
        <p><StatusBadge status={result.status} /></p>
      </div>
    </td></tr>}
  </>
}

function App() {
  const [tokenInput, setTokenInput] = useState('')
  const [token, setToken] = useState('')
  const [showToken, setShowToken] = useState(false)
  const [batches, setBatches] = useState<Batch[]>([])
  const [selected, setSelected] = useState('')
  const [run, setRun] = useState<Run | null>(null)
  const [filter, setFilter] = useState<Filter>('ALL')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [announcement, setAnnouncement] = useState('')
  const tokenRef = useRef<HTMLInputElement>(null)

  function signOut() {
    setToken('')
    setTokenInput('')
    setBatches([])
    setSelected('')
    setRun(null)
    setFilter('ALL')
    setError('')
    setAnnouncement('')
  }

  async function signIn(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const candidate = tokenInput.trim()
    if (!candidate) {
      setError('Enter your workshop token to continue.')
      tokenRef.current?.focus()
      return
    }
    setBusy(true)
    setError('')
    try {
      const available = await listBatches(candidate)
      setToken(candidate)
      setTokenInput('')
      setBatches(available)
      setSelected(available[0]?.id ?? '')
      setAnnouncement(`${available.length} batches available.`)
      const requestedRun = new URLSearchParams(window.location.search).get('run')
      if (requestedRun) {
        try {
          const found = await getRun(candidate, requestedRun)
          setRun(found)
          setAnnouncement(`Run loaded. ${found.summary.total} results.`)
        } catch (loadError) {
          if (loadError instanceof ApiError && loadError.status === 401) {
            signOut()
          }
          setError(messageFor(loadError, 'open'))
        }
      }
    } catch (signInError) {
      setError(messageFor(signInError, 'signin'))
    } finally {
      setBusy(false)
    }
  }

  async function submitRun(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selected) {
      setError('Choose a batch before starting a run.')
      return
    }
    setError('')
    setBusy(true)
    setRun(null)
    const url = new URL(window.location.href)
    url.searchParams.delete('run')
    window.history.replaceState(null, '', url)
    try {
      const completed = await createRun(token, selected)
      setRun(completed)
      setFilter('ALL')
      url.searchParams.set('run', completed.id)
      window.history.replaceState(null, '', url)
      setAnnouncement(`Reconciliation complete. ${completed.summary.total} results.`)
    } catch (runError) {
      if (runError instanceof ApiError && runError.status === 401) signOut()
      setError(messageFor(runError, 'run'))
    } finally {
      setBusy(false)
    }
  }

  const issues = run ? run.summary.total - run.summary.matched : 0
  const visible = run?.results.filter((result) =>
    filter === 'ALL' || (filter === 'ISSUES' && result.status !== 'MATCHED') || result.status === filter,
  ) ?? []

  return <div className="app-shell">
    <header className="topbar">
      <Brand />
      <div className="topbar-center"><span className="workspace-label">WORKSPACE</span><span className="topbar-divider" /> Reconciliation <ChevronDown size={14} /></div>
      <div className="topbar-right"><span className="environment"><span /> WORKSHOP ENVIRONMENT</span>
        {token && <button className="signout" type="button" onClick={signOut} disabled={busy}><LogOut size={15} /> Sign out</button>}
      </div>
    </header>
    <div className="body-layout">
      <aside className="sidebar" aria-label="Workspace navigation">
        <div className="sidebar-heading">WORKSPACE</div>
        <div className="nav-active"><Layers3 size={17} /> Overview <span /></div>
        <div className="sidebar-note">
          <div className="sidebar-note-icon"><Sparkles size={16} /></div>
          <strong>Built for clarity.</strong>
          <p>Find the story behind every transaction.</p>
          <span>WORKSHOP EDITION <ArrowRight size={12} /></span>
        </div>
        <div className="sidebar-footer"><ShieldCheck size={16} /> Local demo workspace</div>
      </aside>
      <main className="main-content">
        {!token ? <div className="welcome-layout">
          <section className="welcome-copy">
            <div className="breadcrumb">WORKSPACE <ChevronRight size={13} /> GET STARTED</div>
            <div className="welcome-tag"><span /> YOUR RECONCILIATION WORKSPACE</div>
            <h1>Every transaction<br /><em>tells a story.</em></h1>
            <p className="welcome-description">Bring your payment records together, find what doesn't match, and move forward with confidence.</p>
            <div className="welcome-steps">
              <div><span>01</span><p><strong>Connect securely</strong><small>Use your workshop merchant token</small></p></div>
              <div><span>02</span><p><strong>Choose a batch</strong><small>Compare merchant and provider records</small></p></div>
              <div><span>03</span><p><strong>Explore the details</strong><small>Find and understand discrepancies</small></p></div>
            </div>
          </section>
          <section className="login-card" aria-labelledby="login-heading">
            <div className="login-icon"><Fingerprint size={25} /></div>
            <div className="eyebrow">LET'S GET STARTED</div>
            <h2 id="login-heading">Welcome to recon.</h2>
            <p>Connect to your merchant workspace to get started.</p>
            <form onSubmit={signIn} noValidate>
              <label htmlFor="token">Workshop token</label>
              <div className="token-field">
                <LockKeyhole size={17} aria-hidden="true" />
                <input ref={tokenRef} id="token" type={showToken ? 'text' : 'password'} value={tokenInput}
                  onChange={(event) => setTokenInput(event.target.value)} placeholder="Enter your token"
                  autoComplete="off" aria-invalid={Boolean(error)} aria-describedby={error ? 'login-error' : 'token-help'} />
                <button type="button" className="icon-button" onClick={() => setShowToken(!showToken)} aria-label={showToken ? 'Hide token' : 'Show token'}>
                  {showToken ? <EyeOff size={17} /> : <Eye size={17} />}
                </button>
              </div>
              <p id="token-help" className="field-help">Your token stays in this browser session's memory.</p>
              {error && <div id="login-error" className="alert" role="alert"><AlertCircle size={17} /> {error}</div>}
              <button className="primary-button login-submit" disabled={busy}>{busy ? <><LoaderCircle className="spin" size={17} /> Connecting...</> : <>Enter workspace <ArrowRight size={17} /></>}</button>
            </form>
            <div className="demo-options"><span>TRY THE WORKSHOP</span><div>
              <button type="button" onClick={() => setTokenInput('workshop-token-a')}>Use merchant A</button>
              <button type="button" onClick={() => setTokenInput('workshop-token-b')}>Use merchant B</button>
            </div><small>Demo tokens only. Not production authentication.</small></div>
          </section>
        </div> : <>
          <div className="breadcrumb">WORKSPACE <ChevronRight size={13} /> OVERVIEW</div>
          <div className="page-heading"><div><div className="eyebrow accent-label">YOUR WORKSPACE <span className="heading-rule" /></div>
            <h1>Reconciliation overview<span className="heading-dot">.</span></h1>
            <p>Every record accounted for. Every difference in view.</p></div>
            <span className="live-tag"><span /> CONNECTED TO DEMO API</span>
          </div>
          {error && <div className="alert workspace-alert" role="alert"><AlertCircle size={17} /> {error}</div>}
          <div className="dashboard-grid">
            <section className="batch-panel panel" aria-labelledby="batch-heading">
              <div className="panel-title"><div className="panel-icon"><FileStack size={17} /></div><div><h2 id="batch-heading">Start a reconciliation</h2><p>Select a batch to compare records.</p></div></div>
              <form onSubmit={submitRun}>
                <fieldset><legend>AVAILABLE BATCHES <span>{batches.length}</span></legend>
                  {batches.length === 0 && <p className="empty-batches">No batches are available for this merchant.</p>}
                  {batches.map((batch) => <label className={`batch-option ${selected === batch.id ? 'selected' : ''}`} key={batch.id}>
                    <input type="radio" name="batch" value={batch.id} checked={selected === batch.id} onChange={() => setSelected(batch.id)} />
                    <span className="batch-symbol"><Layers3 size={17} /></span>
                    <span className="batch-copy"><strong>{batch.id}</strong><small>{batch.merchantRecordCount} merchant · {batch.providerRecordCount} provider</small></span>
                  </label>)}
                </fieldset>
                <button className="primary-button run-button" disabled={busy || !selected}>
                  {busy ? <><LoaderCircle className="spin" size={16} /> Running...</> : <><Play size={15} fill="currentColor" /> Run reconciliation <ArrowRight size={16} /></>}
                </button>
              </form>
              <div className="batch-footnote"><ShieldCheck size={15} /> Runs are private to your merchant.</div>
            </section>
            <section className="summary-section" aria-label="Run summary">
              <div className="section-header"><div><div className="eyebrow">THE BIG PICTURE</div><h2>At a glance</h2></div>
                {run && <span className="complete-tag"><CheckCircle2 size={14} /> COMPLETED</span>}</div>
              {run ? <>
                <div className="summary-grid">
                  <div className="summary-card total"><span className="summary-icon"><Activity size={17} /></span><span className="summary-label">TOTAL RECORDS</span><strong>{run.summary.total}</strong><small>In this reconciliation</small></div>
                  <div className="summary-card"><span className="summary-icon green"><CheckCircle2 size={17} /></span><span className="summary-label">MATCHED</span><strong>{run.summary.matched}</strong><small>Records in agreement</small></div>
                  <div className="summary-card"><span className="summary-icon orange"><AlertCircle size={17} /></span><span className="summary-label">NEED ATTENTION</span><strong>{issues}</strong><small>Discrepancies found</small></div>
                </div>
                <div className="summary-caption"><span><span className="caption-dot" /> Latest run <strong>{run.batchId}</strong></span><span>Run ID: {run.id}</span></div>
              </> : <div className="empty-summary"><span className="empty-icon"><Activity size={23} /></span><div><strong>Your overview starts here</strong><p>Choose a batch and run reconciliation to see your results.</p></div></div>}
            </section>
          </div>
          <section className="results-panel panel" aria-labelledby="results-heading">
            <div className="results-heading"><div><div className="eyebrow">THE DETAILS</div><h2 id="results-heading">Transaction results <span>{run?.summary.total ?? '—'}</span></h2><p>Explore the records behind your reconciliation.</p></div><div className="results-icon"><ArrowDownUp size={18} /></div></div>
            {run ? <>
              <div className="filters" aria-label="Filter results">
                {([
                  ['ALL', `All records ${run.summary.total}`],
                  ['ISSUES', `Needs attention ${issues}`],
                  ['MATCHED', `Matched ${run.summary.matched}`],
                  ['AMOUNT_MISMATCH', 'Amount'],
                  ['CURRENCY_MISMATCH', 'Currency'],
                  ['MISSING_PROVIDER', 'Missing provider'],
                  ['MISSING_MERCHANT', 'Missing merchant'],
                ] as [Filter, string][]).map(([value, label]) => <button key={value} type="button" aria-pressed={filter === value}
                  className={filter === value ? 'active' : ''} onClick={() => setFilter(value)}>{label}</button>)}
              </div>
              <div className="table-scroll"><table><thead><tr><th>PAYMENT REFERENCE</th><th>STATUS</th><th>MERCHANT AMOUNT</th><th>PROVIDER AMOUNT</th></tr></thead>
                <tbody>{visible.map((result) => <ResultsRow key={result.paymentReference} result={result} />)}</tbody></table></div>
              {visible.length === 0 && <div className="no-results">No results match this filter.</div>}
              <div className="table-footer">Showing {visible.length} of {run.summary.total} records <span><CircleHelp size={14} /> Select a row to compare details</span></div>
            </> : <div className="results-empty"><span><ArrowDownUp size={20} /></span><strong>No results yet</strong><p>Your reconciliation results will appear here.</p></div>}
          </section>
          <footer className="main-footer"><span>RECON STUDIO <span> / </span> WORKSHOP EDITION</span><span>Designed for a clearer picture <Sparkles size={13} /></span></footer>
        </>}
        <div className="sr-only" role="status" aria-live="polite">{announcement}</div>
      </main>
    </div>
  </div>
}

export default App

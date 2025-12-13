import { useEffect, useState } from 'react'

export default function SSELogStream({ jobId }) {
  const [logs, setLogs] = useState([])
  const [status, setStatus] = useState('connecting')
  const [result, setResult] = useState(null)

  useEffect(() => {
    const eventSource = new EventSource(`/api/analyze/stream/${jobId}`)

    eventSource.onopen = () => {
      setStatus('connected')
    }

    eventSource.addEventListener('progress', (event) => {
      setLogs((prev) => [...prev, event.data])
    })

    eventSource.addEventListener('error', (event) => {
      setStatus('error')
      setLogs((prev) => [...prev, `Error: ${event.data}`])
      eventSource.close()
    })

    eventSource.addEventListener('complete', (event) => {
      setStatus('completed')
      try {
        setResult(JSON.parse(event.data))
      } catch (e) {
        setResult({ error: 'Failed to parse result' })
      }
      eventSource.close()
    })

    return () => {
      eventSource.close()
    }
  }, [jobId])

  return (
    <div className="w-full">
      <div className="bg-gray-900 text-green-400 p-4 rounded-lg font-mono text-sm max-h-96 overflow-y-auto">
        {logs.map((log, index) => (
          <div key={index}>{log}</div>
        ))}
        {status === 'connecting' && <div>Connecting...</div>}
        {status === 'completed' && <div className="text-green-500">✓ Analysis Complete!</div>}
        {status === 'error' && <div className="text-red-500">✗ Analysis Failed</div>}
      </div>
      {result && (
        <div className="mt-4">
          <h3 className="text-lg font-semibold mb-2">Analysis Result:</h3>
          <pre className="bg-gray-100 p-4 rounded overflow-auto">
            {JSON.stringify(result, null, 2)}
          </pre>
        </div>
      )}
    </div>
  )
}


export default function AnalysisCard({ analysis }) {
  if (!analysis) return null

  const severityColors = {
    LOW: 'bg-green-100 text-green-800',
    MEDIUM: 'bg-yellow-100 text-yellow-800',
    HIGH: 'bg-orange-100 text-orange-800',
    CRITICAL: 'bg-red-100 text-red-800',
  }

  return (
    <div className="bg-white rounded-lg shadow-md p-6 mb-4">
      <div className="flex justify-between items-start mb-4">
        <h3 className="text-xl font-semibold">Analysis Result</h3>
        <span className={`px-3 py-1 rounded-full text-sm font-semibold ${
          severityColors[analysis.severity] || severityColors.LOW
        }`}>
          {analysis.severity}
        </span>
      </div>

      {analysis.error && (
        <div className="mb-4">
          <h4 className="font-semibold text-gray-700 mb-2">Error:</h4>
          <p className="text-gray-600">{analysis.error}</p>
        </div>
      )}

      {analysis.rootCause && (
        <div className="mb-4">
          <h4 className="font-semibold text-gray-700 mb-2">Root Cause:</h4>
          <p className="text-gray-600">{analysis.rootCause}</p>
        </div>
      )}

      {analysis.fix && (
        <div className="mb-4">
          <h4 className="font-semibold text-gray-700 mb-2">Suggested Fix:</h4>
          <p className="text-gray-600">{analysis.fix}</p>
        </div>
      )}

      {analysis.lines && analysis.lines.length > 0 && (
        <div>
          <h4 className="font-semibold text-gray-700 mb-2">Affected Lines:</h4>
          <p className="text-gray-600">{analysis.lines.join(', ')}</p>
        </div>
      )}
    </div>
  )
}


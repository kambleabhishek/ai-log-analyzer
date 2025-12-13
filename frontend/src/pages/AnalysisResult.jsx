import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import Navbar from '../components/Navbar'
import SSELogStream from '../components/SSELogStream'
import AnalysisCard from '../components/AnalysisCard'
import api from '../utils/api'

export default function AnalysisResult() {
  const { jobId } = useParams()
  const [analysis, setAnalysis] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchResult = async () => {
      try {
        const response = await api.get(`/analyze/${jobId}`)
        if (response.data.status === 'COMPLETED' && response.data.result) {
          setAnalysis(JSON.parse(response.data.result))
        }
      } catch (error) {
        console.error('Failed to fetch result:', error)
      } finally {
        setLoading(false)
      }
    }

    fetchResult()
    const interval = setInterval(fetchResult, 5000) // Poll every 5 seconds
    return () => clearInterval(interval)
  }, [jobId])

  return (
    <div>
      <Navbar />
      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <h1 className="text-3xl font-bold mb-8">Analysis Results</h1>
        <div className="mb-8">
          <SSELogStream jobId={jobId} />
        </div>
        {analysis && <AnalysisCard analysis={analysis} />}
        {loading && !analysis && (
          <div className="text-center py-8">
            <p className="text-gray-600">Loading analysis results...</p>
          </div>
        )}
      </div>
    </div>
  )
}


import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Navbar from '../components/Navbar'
import FileUploader from '../components/FileUploader'
import api from '../utils/api'

export default function UploadPage() {
  const [uploadedFile, setUploadedFile] = useState(null)
  const [analyzing, setAnalyzing] = useState(false)
  const navigate = useNavigate()

  const handleUploadSuccess = (fileData) => {
    setUploadedFile(fileData)
  }

  const handleAnalyze = async () => {
    if (!uploadedFile) return

    setAnalyzing(true)
    try {
      const response = await api.post('/analyze', { 
        logFileId: uploadedFile.id,
        query: 'Analyze this log file for errors, root causes, and suggested fixes'
      })
      navigate(`/analysis/${response.data.id}`)
    } catch (error) {
      alert('Failed to start analysis: ' + (error.response?.data?.message || error.message))
      setAnalyzing(false)
    }
  }

  return (
    <div>
      <Navbar />
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <h1 className="text-3xl font-bold mb-8">Upload Log File</h1>
        
        <FileUploader onUploadSuccess={handleUploadSuccess} />

        {uploadedFile && (
          <div className="mt-8 bg-green-50 border border-green-200 rounded-lg p-6">
            <h3 className="text-lg font-semibold text-green-800 mb-2">
              File uploaded successfully!
            </h3>
            <p className="text-green-700 mb-4">
              <strong>Filename:</strong> {uploadedFile.filename}<br />
              <strong>Size:</strong> {(uploadedFile.fileSize / 1024).toFixed(2)} KB
            </p>
            <div className="bg-gray-100 p-4 rounded mb-4">
              <p className="text-sm text-gray-600 font-mono whitespace-pre-wrap">
                {uploadedFile.preview}
              </p>
            </div>
            <button
              onClick={handleAnalyze}
              disabled={analyzing}
              className="bg-indigo-600 text-white px-6 py-2 rounded hover:bg-indigo-700 disabled:bg-gray-400"
            >
              {analyzing ? 'Starting Analysis...' : 'Analyze Log File'}
            </button>
          </div>
        )}
      </div>
    </div>
  )
}


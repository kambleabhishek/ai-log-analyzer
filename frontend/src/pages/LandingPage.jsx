import { Link } from 'react-router-dom'
import Navbar from '../components/Navbar'
import PricingSection from '../components/PricingSection'

export default function LandingPage() {
  return (
    <div>
      <Navbar />
      <div className="bg-gradient-to-r from-indigo-600 to-purple-600 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24">
          <div className="text-center">
            <h1 className="text-5xl font-extrabold mb-6">
              AI-Powered Log Analysis
            </h1>
            <p className="text-xl mb-8 max-w-2xl mx-auto">
              Automatically detect errors, find root causes, and get suggested fixes
              using advanced AI technology
            </p>
            <div className="space-x-4">
              <Link
                to="/signup"
                className="bg-white text-indigo-600 px-8 py-3 rounded-lg font-semibold hover:bg-gray-100 inline-block"
              >
                Get Started Free
              </Link>
              <Link
                to="/login"
                className="bg-transparent border-2 border-white text-white px-8 py-3 rounded-lg font-semibold hover:bg-white hover:text-indigo-600 inline-block"
              >
                Sign In
              </Link>
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div className="grid md:grid-cols-3 gap-8">
          <div className="text-center">
            <div className="bg-indigo-100 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
              <span className="text-2xl">🤖</span>
            </div>
            <h3 className="text-xl font-semibold mb-2">AI Analysis</h3>
            <p className="text-gray-600">
              Powered by GPT-4o-mini for intelligent log analysis
            </p>
          </div>
          <div className="text-center">
            <div className="bg-indigo-100 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
              <span className="text-2xl">⚡</span>
            </div>
            <h3 className="text-xl font-semibold mb-2">Real-time Streaming</h3>
            <p className="text-gray-600">
              Watch your analysis progress in real-time with SSE
            </p>
          </div>
          <div className="text-center">
            <div className="bg-indigo-100 rounded-full w-16 h-16 flex items-center justify-center mx-auto mb-4">
              <span className="text-2xl">🔍</span>
            </div>
            <h3 className="text-xl font-semibold mb-2">Vector Search</h3>
            <p className="text-gray-600">
              Find similar errors from past logs using vector embeddings
            </p>
          </div>
        </div>
      </div>

      <PricingSection />
    </div>
  )
}


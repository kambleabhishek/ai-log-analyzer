import { useAuth } from '../utils/AuthContext'
import api from '../utils/api'
import { useNavigate } from 'react-router-dom'

export default function PricingSection() {
  const { isAuthenticated, user } = useAuth()
  const navigate = useNavigate()

  const handleUpgrade = async () => {
    if (!isAuthenticated) {
      navigate('/signup')
      return
    }

    try {
      const response = await api.post('/billing/checkout', {
        successUrl: `${window.location.origin}/dashboard?upgrade=success`,
        cancelUrl: `${window.location.origin}/dashboard`,
      })

      // Redirect to Stripe checkout
      window.location.href = response.data.url
    } catch (error) {
      alert('Failed to create checkout session. Please try again.')
    }
  }

  return (
    <div className="bg-gray-50 py-16">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="text-center mb-12">
          <h2 className="text-3xl font-extrabold text-gray-900">Pricing Plans</h2>
          <p className="mt-4 text-lg text-gray-600">Choose the plan that fits your needs</p>
        </div>

        <div className="grid md:grid-cols-2 gap-8 max-w-4xl mx-auto">
          {/* Free Plan */}
          <div className="bg-white rounded-lg shadow-lg p-8">
            <h3 className="text-2xl font-bold text-gray-900 mb-4">Free</h3>
            <div className="mb-6">
              <span className="text-4xl font-bold">$0</span>
              <span className="text-gray-600">/month</span>
            </div>
            <ul className="space-y-3 mb-8">
              <li className="flex items-center">
                <span className="text-green-500 mr-2">✓</span>
                <span>20MB log analysis per month</span>
              </li>
              <li className="flex items-center">
                <span className="text-green-500 mr-2">✓</span>
                <span>AI-powered error detection</span>
              </li>
              <li className="flex items-center">
                <span className="text-green-500 mr-2">✓</span>
                <span>Basic root cause analysis</span>
              </li>
            </ul>
            {user?.plan === 'FREE' && (
              <button
                disabled
                className="w-full bg-gray-300 text-gray-600 py-2 px-4 rounded cursor-not-allowed"
              >
                Current Plan
              </button>
            )}
          </div>

          {/* Pro Plan */}
          <div className="bg-indigo-600 rounded-lg shadow-lg p-8 text-white">
            <h3 className="text-2xl font-bold mb-4">Pro</h3>
            <div className="mb-6">
              <span className="text-4xl font-bold">$29</span>
              <span className="text-indigo-200">/month</span>
            </div>
            <ul className="space-y-3 mb-8">
              <li className="flex items-center">
                <span className="text-green-300 mr-2">✓</span>
                <span>Unlimited log analysis</span>
              </li>
              <li className="flex items-center">
                <span className="text-green-300 mr-2">✓</span>
                <span>Advanced AI analysis</span>
              </li>
              <li className="flex items-center">
                <span className="text-green-300 mr-2">✓</span>
                <span>Similar error detection</span>
              </li>
              <li className="flex items-center">
                <span className="text-green-300 mr-2">✓</span>
                <span>Priority support</span>
              </li>
            </ul>
            <button
              onClick={handleUpgrade}
              className="w-full bg-white text-indigo-600 py-2 px-4 rounded font-semibold hover:bg-gray-100"
            >
              {user?.plan === 'PRO' ? 'Current Plan' : 'Upgrade to Pro'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}


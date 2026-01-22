'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { accountApi } from '@/lib/api';

export default function OpenAccountPage() {
  const [openChecking, setOpenChecking] = useState(false);
  const [openSavings, setOpenSavings] = useState(false);
  const [initialDeposit, setInitialDeposit] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const router = useRouter();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (!openChecking && !openSavings) {
      setError('Please select at least one account type');
      return;
    }

    const deposit = parseFloat(initialDeposit);
    if (isNaN(deposit) || deposit <= 0) {
      setError('Please enter a valid initial deposit amount');
      return;
    }

    setLoading(true);

    try {
      const response = await accountApi.openAccount({
        openChecking,
        openSavings,
        initialDeposit: deposit,
      });

      if (response.success) {
        setSuccess('Account(s) opened successfully!');
        setTimeout(() => router.push('/dashboard'), 2000);
      } else {
        setError(response.message || 'Failed to open account');
      }
    } catch {
      setError('An error occurred. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Open New Account</h1>

      <div className="max-w-md">
        <form onSubmit={handleSubmit} className="space-y-6">
          {error && (
            <div className="bg-red-50 border border-red-200 text-red-600 px-4 py-3 rounded-md text-sm">
              {error}
            </div>
          )}
          {success && (
            <div className="bg-green-50 border border-green-200 text-green-600 px-4 py-3 rounded-md text-sm">
              {success}
            </div>
          )}

          <div className="space-y-4">
            <p className="text-sm font-medium text-gray-700">Select account type(s):</p>
            <div className="flex items-center">
              <input
                id="checking"
                type="checkbox"
                checked={openChecking}
                onChange={(e) => setOpenChecking(e.target.checked)}
                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
              />
              <label htmlFor="checking" className="ml-2 block text-sm text-gray-900">
                Checking Account
              </label>
            </div>
            <div className="flex items-center">
              <input
                id="savings"
                type="checkbox"
                checked={openSavings}
                onChange={(e) => setOpenSavings(e.target.checked)}
                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
              />
              <label htmlFor="savings" className="ml-2 block text-sm text-gray-900">
                Savings Account (2.5% interest rate)
              </label>
            </div>
          </div>

          <div>
            <label htmlFor="deposit" className="block text-sm font-medium text-gray-700 mb-1">
              Initial Deposit Amount
            </label>
            <div className="relative">
              <span className="absolute left-3 top-2 text-gray-500">$</span>
              <input
                id="deposit"
                type="number"
                step="0.01"
                min="0.01"
                required
                className="pl-7 appearance-none block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                placeholder="0.00"
                value={initialDeposit}
                onChange={(e) => setInitialDeposit(e.target.value)}
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? 'Opening Account...' : 'Open Account'}
          </button>
        </form>
      </div>
    </div>
  );
}

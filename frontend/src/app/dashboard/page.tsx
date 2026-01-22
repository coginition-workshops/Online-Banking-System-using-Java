'use client';

import { useEffect, useState } from 'react';
import { accountApi } from '@/lib/api';
import { AccountOverview } from '@/types';
import AccountCard from '@/components/AccountCard';

export default function DashboardPage() {
  const [overview, setOverview] = useState<AccountOverview | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchOverview = async () => {
      try {
        const response = await accountApi.getOverview();
        if (response.success && response.data) {
          setOverview(response.data);
        } else {
          setError(response.message || 'Failed to fetch account overview');
        }
      } catch {
        setError('An error occurred while fetching account data');
      } finally {
        setLoading(false);
      }
    };

    fetchOverview();
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 border border-red-200 text-red-600 px-4 py-3 rounded-md">
        {error}
      </div>
    );
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Account Overview</h1>
      <p className="text-gray-600 mb-8">Welcome back, {overview?.customerName}!</p>

      <div className="grid md:grid-cols-2 gap-6">
        <AccountCard
          title="Checking Account"
          accountNumber={overview?.checkingAccountNumber ?? null}
          balance={overview?.checkingBalance ?? null}
        />
        <AccountCard
          title="Savings Account"
          accountNumber={overview?.savingsAccountNumber ?? null}
          balance={overview?.savingsBalance ?? null}
          interestRate={overview?.interestRate}
        />
      </div>

      {!overview?.checkingAccountNumber && !overview?.savingsAccountNumber && (
        <div className="mt-8 bg-blue-50 border border-blue-200 text-blue-700 px-4 py-3 rounded-md">
          You don&apos;t have any accounts yet. Visit the &quot;Open Account&quot; tab to create one.
        </div>
      )}
    </div>
  );
}

'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';

export default function OpenAccountPage() {
  const [accountType, setAccountType] = useState<'checking' | 'savings'>('checking');
  const [initialDeposit, setInitialDeposit] = useState('');
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const { openAccount, checkingAccount, savingsAccount, isLoading } = useAccount();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    if (accountType === 'checking' && checkingAccount) {
      setMessage({ type: 'error', text: 'You already have a checking account' });
      return;
    }

    if (accountType === 'savings' && savingsAccount) {
      setMessage({ type: 'error', text: 'You already have a savings account' });
      return;
    }

    const depositAmount = parseFloat(initialDeposit);
    if (isNaN(depositAmount) || depositAmount < 0) {
      setMessage({ type: 'error', text: 'Please enter a valid initial deposit amount' });
      return;
    }

    const success = await openAccount(accountType, depositAmount);
    if (success) {
      setMessage({ type: 'success', text: `Successfully opened a new ${accountType} account with $${depositAmount.toFixed(2)} initial deposit` });
      setInitialDeposit('');
    } else {
      setMessage({ type: 'error', text: 'Failed to open account. Please try again.' });
    }
  };

  return (
    <DashboardLayout>
      <div className="max-w-lg mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">
          <EditableText contentKey="openAccount.title" defaultValue="Open New Account" as="span" />
        </h1>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Open a New Bank Account</h2>
            <p className="text-sm text-gray-500 mt-1">
              Choose the type of account you want to open and make an initial deposit.
            </p>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-4">
              {message && (
                <div className={`px-4 py-3 rounded-lg ${
                  message.type === 'success' 
                    ? 'bg-green-50 border border-green-200 text-green-700' 
                    : 'bg-red-50 border border-red-200 text-red-700'
                }`}>
                  {message.text}
                </div>
              )}

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="openAccount.type" defaultValue="Account Type" as="span" />
                </label>
                <Select
                  value={accountType}
                  onChange={(e) => setAccountType(e.target.value as 'checking' | 'savings')}
                  options={[
                    { value: 'checking', label: 'Checking Account' },
                    { value: 'savings', label: 'Savings Account' }
                  ]}
                />
                {accountType === 'checking' && checkingAccount && (
                  <p className="mt-1 text-sm text-amber-600">You already have a checking account</p>
                )}
                {accountType === 'savings' && savingsAccount && (
                  <p className="mt-1 text-sm text-amber-600">You already have a savings account</p>
                )}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="openAccount.initialDeposit" defaultValue="Initial Deposit" as="span" />
                </label>
                <Input
                  type="number"
                  value={initialDeposit}
                  onChange={(e) => setInitialDeposit(e.target.value)}
                  placeholder="Enter initial deposit amount"
                  min="0"
                  step="0.01"
                />
              </div>

              <Button 
                type="submit" 
                className="w-full" 
                isLoading={isLoading}
                disabled={(accountType === 'checking' && !!checkingAccount) || (accountType === 'savings' && !!savingsAccount)}
              >
                <EditableText contentKey="openAccount.submit" defaultValue="Open Account" as="span" />
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

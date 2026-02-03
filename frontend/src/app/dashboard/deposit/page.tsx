'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';

export default function DepositPage() {
  const [accountType, setAccountType] = useState<'checking' | 'savings'>('checking');
  const [amount, setAmount] = useState('');
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const { deposit, isLoading } = useAccount();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    const depositAmount = parseFloat(amount);
    if (isNaN(depositAmount) || depositAmount <= 0) {
      setMessage({ type: 'error', text: 'Please enter a valid amount greater than 0' });
      return;
    }

    const success = await deposit(accountType, depositAmount);
    if (success) {
      setMessage({ type: 'success', text: `Successfully deposited $${depositAmount.toFixed(2)} to your ${accountType} account` });
      setAmount('');
    } else {
      setMessage({ type: 'error', text: 'Failed to process deposit. Please try again.' });
    }
  };

  return (
    <DashboardLayout>
      <div className="max-w-lg mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">
          <EditableText contentKey="deposit.title" defaultValue="Make a Deposit" as="span" />
        </h1>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Deposit Funds</h2>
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
                  <EditableText contentKey="deposit.account" defaultValue="Deposit To" as="span" />
                </label>
                <Select
                  value={accountType}
                  onChange={(e) => setAccountType(e.target.value as 'checking' | 'savings')}
                  options={[
                    { value: 'checking', label: 'Checking Account' },
                    { value: 'savings', label: 'Savings Account' }
                  ]}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="deposit.amount" defaultValue="Amount" as="span" />
                </label>
                <Input
                  type="number"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  placeholder="Enter amount"
                  min="0.01"
                  step="0.01"
                />
              </div>

              <Button type="submit" className="w-full" isLoading={isLoading}>
                <EditableText contentKey="deposit.submit" defaultValue="Deposit" as="span" />
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';

export default function WithdrawPage() {
  const [accountType, setAccountType] = useState<'checking' | 'savings'>('checking');
  const [amount, setAmount] = useState('');
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const { withdraw, checkingAccount, savingsAccount, isLoading } = useAccount();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    const withdrawAmount = parseFloat(amount);
    if (isNaN(withdrawAmount) || withdrawAmount <= 0) {
      setMessage({ type: 'error', text: 'Please enter a valid amount greater than 0' });
      return;
    }

    const currentBalance = accountType === 'checking' 
      ? checkingAccount?.balance || 0 
      : savingsAccount?.balance || 0;

    if (withdrawAmount > currentBalance) {
      setMessage({ type: 'error', text: 'Insufficient funds in your account' });
      return;
    }

    const success = await withdraw(accountType, withdrawAmount);
    if (success) {
      setMessage({ type: 'success', text: `Successfully withdrew $${withdrawAmount.toFixed(2)} from your ${accountType} account` });
      setAmount('');
    } else {
      setMessage({ type: 'error', text: 'Failed to process withdrawal. Please try again.' });
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  return (
    <DashboardLayout>
      <div className="max-w-lg mx-auto">
        <h1 className="text-2xl font-bold text-gray-900 mb-6">
          <EditableText contentKey="withdraw.title" defaultValue="Make a Withdrawal" as="span" />
        </h1>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Withdraw Funds</h2>
            <p className="text-sm text-gray-500 mt-1">
              Available: {formatCurrency(
                accountType === 'checking' 
                  ? checkingAccount?.balance || 0 
                  : savingsAccount?.balance || 0
              )}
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
                  <EditableText contentKey="withdraw.account" defaultValue="Withdraw From" as="span" />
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
                  <EditableText contentKey="withdraw.amount" defaultValue="Amount" as="span" />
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
                <EditableText contentKey="withdraw.submit" defaultValue="Make Withdrawal" as="span" />
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';

export default function TransferPage() {
  const [fromAccount, setFromAccount] = useState<'checking' | 'savings'>('checking');
  const [toAccount, setToAccount] = useState<'checking' | 'savings'>('savings');
  const [amount, setAmount] = useState('');
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);
  const { transfer, checkingAccount, savingsAccount, isLoading } = useAccount();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    if (fromAccount === toAccount) {
      setMessage({ type: 'error', text: 'Cannot transfer to the same account' });
      return;
    }

    const transferAmount = parseFloat(amount);
    if (isNaN(transferAmount) || transferAmount <= 0) {
      setMessage({ type: 'error', text: 'Please enter a valid amount greater than 0' });
      return;
    }

    const currentBalance = fromAccount === 'checking' 
      ? checkingAccount?.balance || 0 
      : savingsAccount?.balance || 0;

    if (transferAmount > currentBalance) {
      setMessage({ type: 'error', text: 'Insufficient funds in source account' });
      return;
    }

    const success = await transfer(fromAccount, toAccount, transferAmount);
    if (success) {
      setMessage({ type: 'success', text: `Successfully transferred $${transferAmount.toFixed(2)} from ${fromAccount} to ${toAccount}` });
      setAmount('');
    } else {
      setMessage({ type: 'error', text: 'Failed to process transfer. Please try again.' });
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
          <EditableText contentKey="transfer.title" defaultValue="Transfer Funds" as="span" />
        </h1>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Transfer Between Accounts</h2>
            <div className="text-sm text-gray-500 mt-2 space-y-1">
              <p>Checking: {formatCurrency(checkingAccount?.balance || 0)}</p>
              <p>Savings: {formatCurrency(savingsAccount?.balance || 0)}</p>
            </div>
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
                  <EditableText contentKey="transfer.from" defaultValue="Transfer From" as="span" />
                </label>
                <Select
                  value={fromAccount}
                  onChange={(e) => setFromAccount(e.target.value as 'checking' | 'savings')}
                  options={[
                    { value: 'checking', label: 'Checking Account' },
                    { value: 'savings', label: 'Savings Account' }
                  ]}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="transfer.to" defaultValue="Transfer To" as="span" />
                </label>
                <Select
                  value={toAccount}
                  onChange={(e) => setToAccount(e.target.value as 'checking' | 'savings')}
                  options={[
                    { value: 'checking', label: 'Checking Account' },
                    { value: 'savings', label: 'Savings Account' }
                  ]}
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="transfer.amount" defaultValue="Amount" as="span" />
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
                <EditableText contentKey="transfer.submit" defaultValue="Make Transfer" as="span" />
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

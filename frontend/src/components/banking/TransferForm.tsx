'use client';

import React, { useState } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Select } from '@/components/ui/select';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Spinner } from '@/components/ui/spinner';
import { ApiError } from '@/types';
import apiService from '@/services/api';
import { formatCurrency } from '@/lib/utils';
import { ArrowLeftRight } from 'lucide-react';

const accountOptions = [
  { value: 'CHECKING', label: 'Checking' },
  { value: 'SAVINGS', label: 'Savings' },
];

export function TransferForm() {
  const [fromAccountType, setFromAccountType] = useState<'CHECKING' | 'SAVINGS'>('CHECKING');
  const [toAccountType, setToAccountType] = useState<'CHECKING' | 'SAVINGS'>('SAVINGS');
  const [amount, setAmount] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (fromAccountType === toAccountType) {
      setError('Please select different accounts for transfer');
      return;
    }

    const amountValue = parseFloat(amount);
    if (!amount || isNaN(amountValue) || amountValue <= 0) {
      setError('Please enter a valid amount');
      return;
    }

    setIsLoading(true);
    try {
      const transaction = await apiService.transfer({
        fromAccountType,
        toAccountType,
        amount: amountValue,
      });
      setSuccess(
        `Successfully transferred ${formatCurrency(amountValue)} from ${fromAccountType.toLowerCase()} to ${toAccountType.toLowerCase()} account. Transaction #${transaction.transactionNumber}`
      );
      setAmount('');
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError.message || 'Transfer failed. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card className="max-w-md mx-auto">
      <CardHeader>
        <div className="flex items-center gap-2">
          <ArrowLeftRight className="h-6 w-6 text-blue-600" />
          <CardTitle>Transfer Funds</CardTitle>
        </div>
        <CardDescription>Move money between your accounts</CardDescription>
      </CardHeader>
      <form onSubmit={handleSubmit}>
        <CardContent className="space-y-4">
          {error && (
            <Alert variant="destructive">
              <AlertDescription>{error}</AlertDescription>
            </Alert>
          )}
          {success && (
            <Alert variant="success">
              <AlertDescription>{success}</AlertDescription>
            </Alert>
          )}
          <Select
            label="Transfer From"
            value={fromAccountType}
            onChange={(e) => setFromAccountType(e.target.value as 'CHECKING' | 'SAVINGS')}
            options={accountOptions}
            disabled={isLoading}
          />
          <Select
            label="Transfer To"
            value={toAccountType}
            onChange={(e) => setToAccountType(e.target.value as 'CHECKING' | 'SAVINGS')}
            options={accountOptions}
            disabled={isLoading}
          />
          <Input
            label="Amount to Transfer"
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="0.00"
            disabled={isLoading}
          />
          <Button type="submit" className="w-full" disabled={isLoading}>
            {isLoading ? <Spinner size="sm" /> : 'Make Transfer'}
          </Button>
        </CardContent>
      </form>
    </Card>
  );
}

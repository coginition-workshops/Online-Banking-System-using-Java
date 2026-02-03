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
import { ArrowUpFromLine } from 'lucide-react';

const accountOptions = [
  { value: 'CHECKING', label: 'Checking' },
  { value: 'SAVINGS', label: 'Savings' },
];

export function WithdrawForm() {
  const [accountType, setAccountType] = useState<'CHECKING' | 'SAVINGS'>('CHECKING');
  const [amount, setAmount] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    const amountValue = parseFloat(amount);
    if (!amount || isNaN(amountValue) || amountValue <= 0) {
      setError('Please enter a valid amount');
      return;
    }

    setIsLoading(true);
    try {
      const transaction = await apiService.withdraw({
        accountType,
        amount: amountValue,
      });
      setSuccess(
        `Successfully withdrew ${formatCurrency(amountValue)} from your ${accountType.toLowerCase()} account. Transaction #${transaction.transactionNumber}`
      );
      setAmount('');
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError.message || 'Withdrawal failed. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card className="max-w-md mx-auto">
      <CardHeader>
        <div className="flex items-center gap-2">
          <ArrowUpFromLine className="h-6 w-6 text-red-600" />
          <CardTitle>Withdraw Funds</CardTitle>
        </div>
        <CardDescription>Withdraw money from your account</CardDescription>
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
            label="Withdraw From"
            value={accountType}
            onChange={(e) => setAccountType(e.target.value as 'CHECKING' | 'SAVINGS')}
            options={accountOptions}
            disabled={isLoading}
          />
          <Input
            label="Amount to Withdraw"
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="0.00"
            disabled={isLoading}
          />
          <Button type="submit" className="w-full" disabled={isLoading}>
            {isLoading ? <Spinner size="sm" /> : 'Make Withdrawal'}
          </Button>
        </CardContent>
      </form>
    </Card>
  );
}

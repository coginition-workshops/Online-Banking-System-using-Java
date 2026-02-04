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
import { ArrowDownToLine } from 'lucide-react';

const accountOptions = [
  { value: 'CHECKING', label: 'Checking' },
  { value: 'SAVINGS', label: 'Savings' },
];

export function DepositForm() {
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
      const transaction = await apiService.deposit({
        accountType,
        amount: amountValue,
      });
      setSuccess(
        `Successfully deposited ${formatCurrency(amountValue)} to your ${accountType.toLowerCase()} account. Transaction #${transaction.transactionNumber}`
      );
      setAmount('');
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError.message || 'Deposit failed. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card className="max-w-md mx-auto">
      <CardHeader>
        <div className="flex items-center gap-2">
          <ArrowDownToLine className="h-6 w-6 text-green-600" />
          <CardTitle>Deposit Funds</CardTitle>
        </div>
        <CardDescription>Add money to your account</CardDescription>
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
            label="Deposit To"
            value={accountType}
            onChange={(e) => setAccountType(e.target.value as 'CHECKING' | 'SAVINGS')}
            options={accountOptions}
            disabled={isLoading}
          />
          <Input
            label="Amount to Deposit"
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="0.00"
            disabled={isLoading}
          />
          <Button type="submit" className="w-full" disabled={isLoading}>
            {isLoading ? <Spinner size="sm" /> : 'Deposit'}
          </Button>
        </CardContent>
      </form>
    </Card>
  );
}

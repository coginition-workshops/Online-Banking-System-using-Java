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
import { Plus } from 'lucide-react';

const accountOptions = [
  { value: 'CHECKING', label: 'Checking' },
  { value: 'SAVINGS', label: 'Savings' },
];

export function OpenAccountForm() {
  const [accountType, setAccountType] = useState<'CHECKING' | 'SAVINGS'>('CHECKING');
  const [customerName, setCustomerName] = useState('');
  const [accountNumber, setAccountNumber] = useState('');
  const [openingDeposit, setOpeningDeposit] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!customerName.trim()) {
      setError('Please enter customer name');
      return;
    }
    if (!accountNumber.trim()) {
      setError('Please enter account number');
      return;
    }

    const depositValue = parseFloat(openingDeposit);
    if (!openingDeposit || isNaN(depositValue) || depositValue < 0) {
      setError('Please enter a valid opening deposit amount');
      return;
    }

    setIsLoading(true);
    try {
      await apiService.openAccount({
        accountType,
        customerName,
        accountNumber,
        openingDeposit: depositValue,
      });
      setSuccess(
        `Successfully opened ${accountType.toLowerCase()} account with an initial deposit of ${formatCurrency(depositValue)}`
      );
      setCustomerName('');
      setAccountNumber('');
      setOpeningDeposit('');
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError.message || 'Failed to open account. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card className="max-w-md mx-auto">
      <CardHeader>
        <div className="flex items-center gap-2">
          <Plus className="h-6 w-6 text-blue-600" />
          <CardTitle>Open Bank Account</CardTitle>
        </div>
        <CardDescription>Create a new checking or savings account</CardDescription>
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
            label="Account Type"
            value={accountType}
            onChange={(e) => setAccountType(e.target.value as 'CHECKING' | 'SAVINGS')}
            options={accountOptions}
            disabled={isLoading}
          />
          <Input
            label="Customer Name"
            type="text"
            value={customerName}
            onChange={(e) => setCustomerName(e.target.value)}
            placeholder="Enter customer name"
            disabled={isLoading}
          />
          <Input
            label="Account Number"
            type="text"
            value={accountNumber}
            onChange={(e) => setAccountNumber(e.target.value)}
            placeholder="Enter account number"
            disabled={isLoading}
          />
          <Input
            label="Opening Deposit"
            type="number"
            step="0.01"
            min="0"
            value={openingDeposit}
            onChange={(e) => setOpeningDeposit(e.target.value)}
            placeholder="0.00"
            disabled={isLoading}
          />
          <Button type="submit" className="w-full" disabled={isLoading}>
            {isLoading ? <Spinner size="sm" /> : 'Open Account'}
          </Button>
        </CardContent>
      </form>
    </Card>
  );
}

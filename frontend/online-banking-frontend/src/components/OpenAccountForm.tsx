import React, { useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { accountService } from '../services/api';
import { Card, CardContent, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Select } from './ui/select';

interface OpenAccountFormProps {
  onSuccess?: () => void;
}

export function OpenAccountForm({ onSuccess }: OpenAccountFormProps) {
  const { user } = useAuth();
  const [accountType, setAccountType] = useState<'Checking' | 'Savings'>('Checking');
  const [userName, setUserName] = useState(user?.username || '');
  const [customerName, setCustomerName] = useState(user?.customerName || '');
  const [accountNumber, setAccountNumber] = useState('');
  const [openingDeposit, setOpeningDeposit] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    if (!accountNumber.trim()) {
      alert('Please enter an account number');
      return;
    }
    if (!openingDeposit.trim() || parseFloat(openingDeposit) <= 0) {
      alert('Please enter a valid opening deposit amount');
      return;
    }

    if (!user) return;

    setIsLoading(true);
    try {
      const response = await accountService.openAccount(user.username, {
        accountType,
        userName,
        customerName,
        accountNumber,
        openingDeposit: parseFloat(openingDeposit),
      });

      if (response.success) {
        setMessage({ type: 'success', text: 'Account opened successfully!' });
        setAccountNumber('');
        setOpeningDeposit('');
        onSuccess?.();
      } else {
        setMessage({ type: 'error', text: response.message || 'Failed to open account' });
      }
    } catch {
      setMessage({ type: 'error', text: 'An error occurred while opening the account' });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Open New Bank Account</CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit} className="space-y-4 max-w-md">
          {message && (
            <div
              className={`px-4 py-3 rounded ${
                message.type === 'success'
                  ? 'bg-green-50 border border-green-200 text-green-700'
                  : 'bg-red-50 border border-red-200 text-red-700'
              }`}
            >
              {message.text}
            </div>
          )}

          <div className="space-y-2">
            <Label htmlFor="accountType">Account Type</Label>
            <Select
              id="accountType"
              value={accountType}
              onChange={(e) => setAccountType(e.target.value as 'Checking' | 'Savings')}
            >
              <option value="Checking">Checking</option>
              <option value="Savings">Savings</option>
            </Select>
          </div>

          <div className="space-y-2">
            <Label htmlFor="userName">User Name</Label>
            <Input
              id="userName"
              type="text"
              value={userName}
              onChange={(e) => setUserName(e.target.value)}
              disabled
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="customerName">Customer Name</Label>
            <Input
              id="customerName"
              type="text"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
              disabled
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="accountNumber">Account Number</Label>
            <Input
              id="accountNumber"
              type="text"
              placeholder="Enter account number"
              value={accountNumber}
              onChange={(e) => setAccountNumber(e.target.value)}
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="openingDeposit">Opening Deposit ($)</Label>
            <Input
              id="openingDeposit"
              type="number"
              step="0.01"
              min="0"
              placeholder="Enter opening deposit amount"
              value={openingDeposit}
              onChange={(e) => setOpeningDeposit(e.target.value)}
            />
          </div>

          <Button type="submit" disabled={isLoading}>
            {isLoading ? 'Opening Account...' : 'Open Account'}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

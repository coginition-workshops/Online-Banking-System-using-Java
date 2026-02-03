import React, { useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { accountService } from '../services/api';
import { Card, CardContent, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Select } from './ui/select';

interface DepositFormProps {
  onSuccess?: () => void;
}

export function DepositForm({ onSuccess }: DepositFormProps) {
  const { user } = useAuth();
  const [accountType, setAccountType] = useState<'Checking' | 'Savings'>('Checking');
  const [amount, setAmount] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    if (!amount.trim() || parseFloat(amount) <= 0) {
      alert('Please enter a valid deposit amount');
      return;
    }

    if (!user) return;

    setIsLoading(true);
    try {
      const response = await accountService.deposit(user.username, {
        accountType,
        amount: parseFloat(amount),
      });

      if (response.success) {
        setMessage({ type: 'success', text: `Successfully deposited $${parseFloat(amount).toFixed(2)} to your ${accountType} account!` });
        setAmount('');
        onSuccess?.();
      } else {
        setMessage({ type: 'error', text: response.message || 'Failed to make deposit' });
      }
    } catch {
      setMessage({ type: 'error', text: 'An error occurred while processing the deposit' });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Make a Deposit</CardTitle>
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
            <Label htmlFor="depositTo">Deposit To</Label>
            <Select
              id="depositTo"
              value={accountType}
              onChange={(e) => setAccountType(e.target.value as 'Checking' | 'Savings')}
            >
              <option value="Checking">Checking</option>
              <option value="Savings">Savings</option>
            </Select>
          </div>

          <div className="space-y-2">
            <Label htmlFor="amount">Amount to Deposit ($)</Label>
            <Input
              id="amount"
              type="number"
              step="0.01"
              min="0"
              placeholder="Enter deposit amount"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
            />
          </div>

          <Button type="submit" disabled={isLoading}>
            {isLoading ? 'Processing...' : 'Deposit'}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

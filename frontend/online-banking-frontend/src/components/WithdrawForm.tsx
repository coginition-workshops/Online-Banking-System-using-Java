import React, { useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { accountService } from '../services/api';
import { Card, CardContent, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Input } from './ui/input';
import { Label } from './ui/label';
import { Select } from './ui/select';

interface WithdrawFormProps {
  onSuccess?: () => void;
}

export function WithdrawForm({ onSuccess }: WithdrawFormProps) {
  const { user } = useAuth();
  const [accountType, setAccountType] = useState<'Checking' | 'Savings'>('Checking');
  const [amount, setAmount] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [message, setMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage(null);

    if (!amount.trim() || parseFloat(amount) <= 0) {
      alert('Please enter a valid withdrawal amount');
      return;
    }

    if (!user) return;

    setIsLoading(true);
    try {
      const response = await accountService.withdraw(user.username, {
        accountType,
        amount: parseFloat(amount),
      });

      if (response.success) {
        setMessage({ type: 'success', text: `Successfully withdrew $${parseFloat(amount).toFixed(2)} from your ${accountType} account!` });
        setAmount('');
        onSuccess?.();
      } else {
        setMessage({ type: 'error', text: response.message || 'Failed to make withdrawal' });
      }
    } catch {
      setMessage({ type: 'error', text: 'An error occurred while processing the withdrawal' });
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Card>
      <CardHeader>
        <CardTitle>Make a Withdrawal</CardTitle>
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
            <Label htmlFor="withdrawFrom">Withdraw From</Label>
            <Select
              id="withdrawFrom"
              value={accountType}
              onChange={(e) => setAccountType(e.target.value as 'Checking' | 'Savings')}
            >
              <option value="Checking">Checking</option>
              <option value="Savings">Savings</option>
            </Select>
          </div>

          <div className="space-y-2">
            <Label htmlFor="amount">Amount to Withdraw ($)</Label>
            <Input
              id="amount"
              type="number"
              step="0.01"
              min="0"
              placeholder="Enter withdrawal amount"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
            />
          </div>

          <Button type="submit" disabled={isLoading}>
            {isLoading ? 'Processing...' : 'Make Withdrawal'}
          </Button>
        </form>
      </CardContent>
    </Card>
  );
}

import React, { useEffect, useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { accountService } from '../services/api';
import { AccountOverview as AccountOverviewType } from '../types';
import { Card, CardContent, CardHeader, CardTitle } from './ui/card';
import { Button } from './ui/button';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from './ui/table';
import { RefreshCw, Wallet, PiggyBank } from 'lucide-react';

export function AccountOverview() {
  const { user } = useAuth();
  const [overview, setOverview] = useState<AccountOverviewType | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const fetchOverview = async () => {
    if (!user) return;
    setIsLoading(true);
    try {
      const response = await accountService.getOverview(user.username);
      if (response.success && response.data) {
        setOverview(response.data);
      }
    } catch (error) {
      console.error('Failed to fetch account overview:', error);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchOverview();
  }, [user]); // eslint-disable-line react-hooks/exhaustive-deps

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(amount);
  };

  const maskAccountNumber = (accountNumber: string) => {
    if (accountNumber.length <= 4) return accountNumber;
    return '****' + accountNumber.slice(-4);
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <RefreshCw className="h-8 w-8 animate-spin text-indigo-600" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h3 className="text-lg font-semibold text-gray-800">Your Accounts</h3>
        <Button variant="outline" size="sm" onClick={fetchOverview}>
          <RefreshCw className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      </div>

      <div className="grid md:grid-cols-2 gap-6">
        <Card className="border-l-4 border-l-blue-500">
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium text-gray-600">Checking Account</CardTitle>
            <Wallet className="h-5 w-5 text-blue-500" />
          </CardHeader>
          <CardContent>
            {overview?.checkingAccount ? (
              <div className="space-y-2">
                <p className="text-2xl font-bold text-gray-900">
                  {formatCurrency(overview.checkingAccount.balance)}
                </p>
                <p className="text-sm text-gray-500">
                  Account: {maskAccountNumber(overview.checkingAccount.accountNumber)}
                </p>
              </div>
            ) : (
              <p className="text-gray-500">No checking account found</p>
            )}
          </CardContent>
        </Card>

        <Card className="border-l-4 border-l-green-500">
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium text-gray-600">Savings Account</CardTitle>
            <PiggyBank className="h-5 w-5 text-green-500" />
          </CardHeader>
          <CardContent>
            {overview?.savingsAccount ? (
              <div className="space-y-2">
                <p className="text-2xl font-bold text-gray-900">
                  {formatCurrency(overview.savingsAccount.balance)}
                </p>
                <p className="text-sm text-gray-500">
                  Account: {maskAccountNumber(overview.savingsAccount.accountNumber)}
                </p>
              </div>
            ) : (
              <p className="text-gray-500">No savings account found</p>
            )}
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="text-base">Account Summary</CardTitle>
        </CardHeader>
        <CardContent>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Account Type</TableHead>
                <TableHead>Account Number</TableHead>
                <TableHead className="text-right">Balance</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {overview?.checkingAccount && (
                <TableRow>
                  <TableCell className="font-medium">Checking Account</TableCell>
                  <TableCell>{maskAccountNumber(overview.checkingAccount.accountNumber)}</TableCell>
                  <TableCell className="text-right">{formatCurrency(overview.checkingAccount.balance)}</TableCell>
                </TableRow>
              )}
              {overview?.savingsAccount && (
                <TableRow>
                  <TableCell className="font-medium">Savings Account</TableCell>
                  <TableCell>{maskAccountNumber(overview.savingsAccount.accountNumber)}</TableCell>
                  <TableCell className="text-right">{formatCurrency(overview.savingsAccount.balance)}</TableCell>
                </TableRow>
              )}
              {!overview?.checkingAccount && !overview?.savingsAccount && (
                <TableRow>
                  <TableCell colSpan={3} className="text-center text-gray-500">
                    No accounts found. Please open an account to get started.
                  </TableCell>
                </TableRow>
              )}
            </TableBody>
          </Table>
        </CardContent>
      </Card>
    </div>
  );
}

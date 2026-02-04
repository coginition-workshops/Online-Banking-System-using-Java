'use client';

import React, { useState, useEffect } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Spinner } from '@/components/ui/spinner';
import { AccountOverview as AccountOverviewType, ApiError } from '@/types';
import { formatCurrency, maskAccountNumber } from '@/lib/utils';
import apiService from '@/services/api';
import { CreditCard, PiggyBank, RefreshCw } from 'lucide-react';

export function AccountOverview() {
  const [accounts, setAccounts] = useState<AccountOverviewType | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchAccounts = async () => {
    setIsLoading(true);
    setError(null);
    try {
      const data = await apiService.getAccountOverview();
      setAccounts(data);
    } catch (err) {
      const apiError = err as ApiError;
      setError(apiError.message || 'Failed to load account information');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchAccounts();
  }, []);

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-12">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error) {
    return (
      <Alert variant="destructive">
        <AlertDescription>{error}</AlertDescription>
      </Alert>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-900">Account Overview</h2>
        <Button variant="outline" size="sm" onClick={fetchAccounts}>
          <RefreshCw className="h-4 w-4 mr-2" />
          Refresh
        </Button>
      </div>

      <div className="grid gap-6 md:grid-cols-2">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium text-gray-500">
              Checking Account
            </CardTitle>
            <CreditCard className="h-5 w-5 text-blue-600" />
          </CardHeader>
          <CardContent>
            {accounts?.checkingAccount ? (
              <>
                <div className="text-2xl font-bold">
                  {formatCurrency(accounts.checkingAccount.balance)}
                </div>
                <p className="text-xs text-gray-500 mt-1">
                  Account: {maskAccountNumber(accounts.checkingAccount.accountNumber)}
                </p>
              </>
            ) : (
              <p className="text-gray-500">No checking account</p>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium text-gray-500">
              Savings Account
            </CardTitle>
            <PiggyBank className="h-5 w-5 text-green-600" />
          </CardHeader>
          <CardContent>
            {accounts?.savingsAccount ? (
              <>
                <div className="text-2xl font-bold">
                  {formatCurrency(accounts.savingsAccount.balance)}
                </div>
                <p className="text-xs text-gray-500 mt-1">
                  Account: {maskAccountNumber(accounts.savingsAccount.accountNumber)}
                </p>
              </>
            ) : (
              <p className="text-gray-500">No savings account</p>
            )}
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle className="text-lg">Account Summary</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b bg-gray-50">
                  <th className="text-left py-3 px-4 font-medium text-gray-600">Account Type</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-600">Account Number</th>
                  <th className="text-right py-3 px-4 font-medium text-gray-600">Balance</th>
                </tr>
              </thead>
              <tbody>
                {accounts?.checkingAccount && (
                  <tr className="border-b hover:bg-gray-50">
                    <td className="py-3 px-4">Checking Account</td>
                    <td className="py-3 px-4">{maskAccountNumber(accounts.checkingAccount.accountNumber)}</td>
                    <td className="py-3 px-4 text-right font-medium">
                      {formatCurrency(accounts.checkingAccount.balance)}
                    </td>
                  </tr>
                )}
                {accounts?.savingsAccount && (
                  <tr className="border-b hover:bg-gray-50">
                    <td className="py-3 px-4">Savings Account</td>
                    <td className="py-3 px-4">{maskAccountNumber(accounts.savingsAccount.accountNumber)}</td>
                    <td className="py-3 px-4 text-right font-medium">
                      {formatCurrency(accounts.savingsAccount.balance)}
                    </td>
                  </tr>
                )}
                {!accounts?.checkingAccount && !accounts?.savingsAccount && (
                  <tr>
                    <td colSpan={3} className="py-6 text-center text-gray-500">
                      No accounts found. Open a new account to get started.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

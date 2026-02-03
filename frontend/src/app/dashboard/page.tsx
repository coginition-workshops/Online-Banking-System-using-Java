'use client';

import React from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { RefreshCw } from 'lucide-react';

export default function AccountOverviewPage() {
  const { checkingAccount, savingsAccount, isLoading, fetchAccounts } = useAccount();

  const handleRefresh = () => {
    if (checkingAccount?.customerId) {
      fetchAccounts(checkingAccount.customerId);
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  const maskAccountNumber = (accountNumber: string) => {
    if (accountNumber.length <= 4) return accountNumber;
    return '****' + accountNumber.slice(-4);
  };

  return (
    <DashboardLayout>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-gray-900">
            <EditableText contentKey="overview.title" defaultValue="Account Overview" as="span" />
          </h1>
          <Button variant="outline" onClick={handleRefresh} disabled={isLoading}>
            <RefreshCw size={16} className={`mr-2 ${isLoading ? 'animate-spin' : ''}`} />
            Refresh
          </Button>
        </div>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Your Accounts</h2>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <div className="flex justify-center py-8">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="bg-gray-50 border-b">
                      <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">
                        <EditableText contentKey="overview.accountType" defaultValue="Account Type" as="span" />
                      </th>
                      <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">
                        <EditableText contentKey="overview.accountNumber" defaultValue="Account Number" as="span" />
                      </th>
                      <th className="px-6 py-3 text-right text-sm font-semibold text-gray-700">
                        <EditableText contentKey="overview.balance" defaultValue="Balance" as="span" />
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {checkingAccount && (
                      <tr className="border-b hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm text-gray-900">Checking Account</td>
                        <td className="px-6 py-4 text-sm text-gray-600 font-mono">
                          {maskAccountNumber(checkingAccount.accountNumber)}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900 text-right font-semibold">
                          {formatCurrency(checkingAccount.balance)}
                        </td>
                      </tr>
                    )}
                    {savingsAccount && (
                      <tr className="border-b hover:bg-gray-50">
                        <td className="px-6 py-4 text-sm text-gray-900">Savings Account</td>
                        <td className="px-6 py-4 text-sm text-gray-600 font-mono">
                          {maskAccountNumber(savingsAccount.accountNumber)}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900 text-right font-semibold">
                          {formatCurrency(savingsAccount.balance)}
                        </td>
                      </tr>
                    )}
                    {!checkingAccount && !savingsAccount && (
                      <tr>
                        <td colSpan={3} className="px-6 py-8 text-center text-gray-500">
                          No accounts found. Please open an account to get started.
                        </td>
                      </tr>
                    )}
                  </tbody>
                  {(checkingAccount || savingsAccount) && (
                    <tfoot>
                      <tr className="bg-blue-50">
                        <td colSpan={2} className="px-6 py-4 text-sm font-semibold text-gray-900">
                          Total Balance
                        </td>
                        <td className="px-6 py-4 text-sm text-blue-700 text-right font-bold">
                          {formatCurrency(
                            (checkingAccount?.balance || 0) + (savingsAccount?.balance || 0)
                          )}
                        </td>
                      </tr>
                    </tfoot>
                  )}
                </table>
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

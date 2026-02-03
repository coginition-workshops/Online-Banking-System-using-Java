'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useAccount } from '@/context/AccountContext';
import { EditableText } from '@/components/ui/EditableText';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Transaction } from '@/types';

export default function TransactionsPage() {
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [filteredTransactions, setFilteredTransactions] = useState<Transaction[]>([]);
  const [hasSearched, setHasSearched] = useState(false);
  const { transactions, searchTransactions, isLoading } = useAccount();

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    setHasSearched(true);
    
    if (startDate && endDate) {
      const results = await searchTransactions(startDate, endDate);
      setFilteredTransactions(results);
    } else {
      setFilteredTransactions(transactions);
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  const getTransactionTypeColor = (type: string) => {
    switch (type) {
      case 'deposit':
        return 'text-green-600 bg-green-50';
      case 'withdraw':
        return 'text-red-600 bg-red-50';
      case 'transfer':
        return 'text-blue-600 bg-blue-50';
      default:
        return 'text-gray-600 bg-gray-50';
    }
  };

  const displayTransactions = hasSearched ? filteredTransactions : transactions;

  return (
    <DashboardLayout>
      <div className="space-y-6">
        <h1 className="text-2xl font-bold text-gray-900">
          <EditableText contentKey="transactions.title" defaultValue="Transaction History" as="span" />
        </h1>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Search Transactions</h2>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSearch} className="flex flex-wrap gap-4 items-end">
              <div className="flex-1 min-w-48">
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="transactions.startDate" defaultValue="Start Date" as="span" />
                </label>
                <Input
                  type="date"
                  value={startDate}
                  onChange={(e) => setStartDate(e.target.value)}
                />
              </div>
              <div className="flex-1 min-w-48">
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  <EditableText contentKey="transactions.endDate" defaultValue="End Date" as="span" />
                </label>
                <Input
                  type="date"
                  value={endDate}
                  onChange={(e) => setEndDate(e.target.value)}
                />
              </div>
              <Button type="submit" isLoading={isLoading}>
                <EditableText contentKey="transactions.search" defaultValue="Search" as="span" />
              </Button>
            </form>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">
              {hasSearched ? 'Search Results' : 'Recent Transactions'}
            </h2>
          </CardHeader>
          <CardContent>
            {isLoading ? (
              <div className="flex justify-center py-8">
                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
              </div>
            ) : displayTransactions.length > 0 ? (
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="bg-gray-50 border-b">
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Transaction #</th>
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Type</th>
                      <th className="px-4 py-3 text-right text-sm font-semibold text-gray-700">Amount</th>
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">From</th>
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">To</th>
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Date</th>
                      <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Time</th>
                    </tr>
                  </thead>
                  <tbody>
                    {displayTransactions.map((transaction) => (
                      <tr key={transaction.transactionNumber} className="border-b hover:bg-gray-50">
                        <td className="px-4 py-3 text-sm text-gray-600 font-mono">
                          {transaction.transactionNumber}
                        </td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-1 rounded-full text-xs font-medium capitalize ${getTransactionTypeColor(transaction.transactionType)}`}>
                            {transaction.transactionType}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-900 text-right font-semibold">
                          {formatCurrency(transaction.transactionAmount)}
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {transaction.fromAccount}
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {transaction.toAccount}
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {transaction.transactionDate}
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {transaction.transactionTime}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <div className="text-center py-8 text-gray-500">
                {hasSearched 
                  ? 'No transactions found for the selected date range.' 
                  : 'No transactions yet. Make a deposit, withdrawal, or transfer to see your transaction history.'}
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

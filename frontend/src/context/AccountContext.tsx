'use client';

import React, { createContext, useContext, useState, useCallback, ReactNode } from 'react';
import { Account, Transaction } from '@/types';

interface AccountContextType {
  checkingAccount: Account | null;
  savingsAccount: Account | null;
  transactions: Transaction[];
  isLoading: boolean;
  fetchAccounts: (userId: string) => Promise<void>;
  deposit: (accountType: 'checking' | 'savings', amount: number) => Promise<boolean>;
  withdraw: (accountType: 'checking' | 'savings', amount: number) => Promise<boolean>;
  transfer: (fromType: 'checking' | 'savings', toType: 'checking' | 'savings', amount: number) => Promise<boolean>;
  openAccount: (accountType: 'checking' | 'savings', initialDeposit: number) => Promise<boolean>;
  searchTransactions: (startDate: string, endDate: string) => Promise<Transaction[]>;
}

const AccountContext = createContext<AccountContextType | undefined>(undefined);

export function AccountProvider({ children }: { children: ReactNode }) {
  const [checkingAccount, setCheckingAccount] = useState<Account | null>(null);
  const [savingsAccount, setSavingsAccount] = useState<Account | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  const fetchAccounts = useCallback(async (userId: string) => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      setCheckingAccount({
        accountNumber: 'CHK-' + Math.random().toString(36).substring(2, 10).toUpperCase(),
        accountType: 'checking',
        balance: 5000.00,
        customerName: userId,
        customerId: userId
      });
      
      setSavingsAccount({
        accountNumber: 'SAV-' + Math.random().toString(36).substring(2, 10).toUpperCase(),
        accountType: 'savings',
        balance: 10000.00,
        customerName: userId,
        customerId: userId,
        interestRate: 0.025
      });
    } finally {
      setIsLoading(false);
    }
  }, []);

  const deposit = useCallback(async (accountType: 'checking' | 'savings', amount: number): Promise<boolean> => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      if (accountType === 'checking' && checkingAccount) {
        setCheckingAccount({
          ...checkingAccount,
          balance: checkingAccount.balance + amount
        });
      } else if (accountType === 'savings' && savingsAccount) {
        setSavingsAccount({
          ...savingsAccount,
          balance: savingsAccount.balance + amount
        });
      }
      
      const newTransaction: Transaction = {
        transactionNumber: 'TXN-' + Date.now(),
        transactionAmount: amount,
        transactionType: 'deposit',
        transactionTime: new Date().toLocaleTimeString(),
        transactionDate: new Date().toLocaleDateString(),
        fromAccount: 'External',
        toAccount: accountType === 'checking' ? checkingAccount?.accountNumber || '' : savingsAccount?.accountNumber || '',
        customerId: checkingAccount?.customerId || ''
      };
      setTransactions(prev => [newTransaction, ...prev]);
      
      return true;
    } finally {
      setIsLoading(false);
    }
  }, [checkingAccount, savingsAccount]);

  const withdraw = useCallback(async (accountType: 'checking' | 'savings', amount: number): Promise<boolean> => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      if (accountType === 'checking' && checkingAccount) {
        if (checkingAccount.balance < amount) return false;
        setCheckingAccount({
          ...checkingAccount,
          balance: checkingAccount.balance - amount
        });
      } else if (accountType === 'savings' && savingsAccount) {
        if (savingsAccount.balance < amount) return false;
        setSavingsAccount({
          ...savingsAccount,
          balance: savingsAccount.balance - amount
        });
      }
      
      const newTransaction: Transaction = {
        transactionNumber: 'TXN-' + Date.now(),
        transactionAmount: amount,
        transactionType: 'withdraw',
        transactionTime: new Date().toLocaleTimeString(),
        transactionDate: new Date().toLocaleDateString(),
        fromAccount: accountType === 'checking' ? checkingAccount?.accountNumber || '' : savingsAccount?.accountNumber || '',
        toAccount: 'External',
        customerId: checkingAccount?.customerId || ''
      };
      setTransactions(prev => [newTransaction, ...prev]);
      
      return true;
    } finally {
      setIsLoading(false);
    }
  }, [checkingAccount, savingsAccount]);

  const transfer = useCallback(async (fromType: 'checking' | 'savings', toType: 'checking' | 'savings', amount: number): Promise<boolean> => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      const fromAccount = fromType === 'checking' ? checkingAccount : savingsAccount;
      if (!fromAccount || fromAccount.balance < amount) return false;
      
      if (fromType === 'checking' && checkingAccount) {
        setCheckingAccount({
          ...checkingAccount,
          balance: checkingAccount.balance - amount
        });
      } else if (fromType === 'savings' && savingsAccount) {
        setSavingsAccount({
          ...savingsAccount,
          balance: savingsAccount.balance - amount
        });
      }
      
      if (toType === 'checking' && checkingAccount) {
        setCheckingAccount(prev => prev ? {
          ...prev,
          balance: prev.balance + amount
        } : null);
      } else if (toType === 'savings' && savingsAccount) {
        setSavingsAccount(prev => prev ? {
          ...prev,
          balance: prev.balance + amount
        } : null);
      }
      
      const newTransaction: Transaction = {
        transactionNumber: 'TXN-' + Date.now(),
        transactionAmount: amount,
        transactionType: 'transfer',
        transactionTime: new Date().toLocaleTimeString(),
        transactionDate: new Date().toLocaleDateString(),
        fromAccount: fromType === 'checking' ? checkingAccount?.accountNumber || '' : savingsAccount?.accountNumber || '',
        toAccount: toType === 'checking' ? checkingAccount?.accountNumber || '' : savingsAccount?.accountNumber || '',
        customerId: checkingAccount?.customerId || ''
      };
      setTransactions(prev => [newTransaction, ...prev]);
      
      return true;
    } finally {
      setIsLoading(false);
    }
  }, [checkingAccount, savingsAccount]);

  const openAccount = useCallback(async (accountType: 'checking' | 'savings', initialDeposit: number): Promise<boolean> => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      const newAccount: Account = {
        accountNumber: (accountType === 'checking' ? 'CHK-' : 'SAV-') + Math.random().toString(36).substring(2, 10).toUpperCase(),
        accountType,
        balance: initialDeposit,
        customerName: checkingAccount?.customerName || savingsAccount?.customerName || '',
        customerId: checkingAccount?.customerId || savingsAccount?.customerId || '',
        ...(accountType === 'savings' && { interestRate: 0.025 })
      };
      
      if (accountType === 'checking') {
        setCheckingAccount(newAccount);
      } else {
        setSavingsAccount(newAccount);
      }
      
      return true;
    } finally {
      setIsLoading(false);
    }
  }, [checkingAccount, savingsAccount]);

  const searchTransactions = useCallback(async (startDate: string, endDate: string): Promise<Transaction[]> => {
    setIsLoading(true);
    try {
      await new Promise(resolve => setTimeout(resolve, 300));
      
      const start = new Date(startDate);
      const end = new Date(endDate);
      
      return transactions.filter(t => {
        const txDate = new Date(t.transactionDate);
        return txDate >= start && txDate <= end;
      });
    } finally {
      setIsLoading(false);
    }
  }, [transactions]);

  return (
    <AccountContext.Provider value={{
      checkingAccount,
      savingsAccount,
      transactions,
      isLoading,
      fetchAccounts,
      deposit,
      withdraw,
      transfer,
      openAccount,
      searchTransactions
    }}>
      {children}
    </AccountContext.Provider>
  );
}

export function useAccount() {
  const context = useContext(AccountContext);
  if (context === undefined) {
    throw new Error('useAccount must be used within an AccountProvider');
  }
  return context;
}

'use client';

import React, { createContext, useContext, useState, useCallback, ReactNode } from 'react';
import { EditableContent } from '@/types';

interface EditableContentContextType {
  content: Record<string, EditableContent>;
  isEditMode: boolean;
  setEditMode: (mode: boolean) => void;
  updateContent: (key: string, value: string) => void;
  getContent: (key: string, defaultValue: string) => string;
}

const defaultContent: Record<string, EditableContent> = {
  'site.name': { id: '1', key: 'site.name', value: 'Bank of Java', page: 'global', type: 'heading' },
  'site.welcome': { id: '2', key: 'site.welcome', value: 'Welcome to Bank of Java!', page: 'global', type: 'heading' },
  'login.title': { id: '3', key: 'login.title', value: 'Sign In', page: 'login', type: 'heading' },
  'login.username': { id: '4', key: 'login.username', value: 'Username', page: 'login', type: 'label' },
  'login.password': { id: '5', key: 'login.password', value: 'Password', page: 'login', type: 'label' },
  'login.submit': { id: '6', key: 'login.submit', value: 'Login', page: 'login', type: 'label' },
  'login.signup': { id: '7', key: 'login.signup', value: 'First time user? Sign Up', page: 'login', type: 'text' },
  'signup.title': { id: '8', key: 'signup.title', value: 'Create Account', page: 'signup', type: 'heading' },
  'signup.username': { id: '9', key: 'signup.username', value: 'Username', page: 'signup', type: 'label' },
  'signup.password': { id: '10', key: 'signup.password', value: 'Password', page: 'signup', type: 'label' },
  'signup.confirmPassword': { id: '11', key: 'signup.confirmPassword', value: 'Confirm Password', page: 'signup', type: 'label' },
  'signup.name': { id: '12', key: 'signup.name', value: 'Full Name', page: 'signup', type: 'label' },
  'signup.submit': { id: '13', key: 'signup.submit', value: 'Register', page: 'signup', type: 'label' },
  'nav.overview': { id: '14', key: 'nav.overview', value: 'Account Overview', page: 'nav', type: 'label' },
  'nav.openAccount': { id: '15', key: 'nav.openAccount', value: 'Open Account', page: 'nav', type: 'label' },
  'nav.deposit': { id: '16', key: 'nav.deposit', value: 'Deposit', page: 'nav', type: 'label' },
  'nav.withdraw': { id: '17', key: 'nav.withdraw', value: 'Withdraw', page: 'nav', type: 'label' },
  'nav.transfer': { id: '18', key: 'nav.transfer', value: 'Transfer', page: 'nav', type: 'label' },
  'nav.transactions': { id: '19', key: 'nav.transactions', value: 'Transactions', page: 'nav', type: 'label' },
  'nav.logout': { id: '20', key: 'nav.logout', value: 'Logout', page: 'nav', type: 'label' },
  'overview.title': { id: '21', key: 'overview.title', value: 'Account Overview', page: 'overview', type: 'heading' },
  'overview.accountType': { id: '22', key: 'overview.accountType', value: 'Account Type', page: 'overview', type: 'label' },
  'overview.accountNumber': { id: '23', key: 'overview.accountNumber', value: 'Account Number', page: 'overview', type: 'label' },
  'overview.balance': { id: '24', key: 'overview.balance', value: 'Balance', page: 'overview', type: 'label' },
  'deposit.title': { id: '25', key: 'deposit.title', value: 'Make a Deposit', page: 'deposit', type: 'heading' },
  'deposit.account': { id: '26', key: 'deposit.account', value: 'Deposit To', page: 'deposit', type: 'label' },
  'deposit.amount': { id: '27', key: 'deposit.amount', value: 'Amount', page: 'deposit', type: 'label' },
  'deposit.submit': { id: '28', key: 'deposit.submit', value: 'Deposit', page: 'deposit', type: 'label' },
  'withdraw.title': { id: '29', key: 'withdraw.title', value: 'Make a Withdrawal', page: 'withdraw', type: 'heading' },
  'withdraw.account': { id: '30', key: 'withdraw.account', value: 'Withdraw From', page: 'withdraw', type: 'label' },
  'withdraw.amount': { id: '31', key: 'withdraw.amount', value: 'Amount', page: 'withdraw', type: 'label' },
  'withdraw.submit': { id: '32', key: 'withdraw.submit', value: 'Withdraw', page: 'withdraw', type: 'label' },
  'transfer.title': { id: '33', key: 'transfer.title', value: 'Transfer Funds', page: 'transfer', type: 'heading' },
  'transfer.from': { id: '34', key: 'transfer.from', value: 'Transfer From', page: 'transfer', type: 'label' },
  'transfer.to': { id: '35', key: 'transfer.to', value: 'Transfer To', page: 'transfer', type: 'label' },
  'transfer.amount': { id: '36', key: 'transfer.amount', value: 'Amount', page: 'transfer', type: 'label' },
  'transfer.submit': { id: '37', key: 'transfer.submit', value: 'Transfer', page: 'transfer', type: 'label' },
  'openAccount.title': { id: '38', key: 'openAccount.title', value: 'Open New Account', page: 'openAccount', type: 'heading' },
  'openAccount.type': { id: '39', key: 'openAccount.type', value: 'Account Type', page: 'openAccount', type: 'label' },
  'openAccount.initialDeposit': { id: '40', key: 'openAccount.initialDeposit', value: 'Initial Deposit', page: 'openAccount', type: 'label' },
  'openAccount.submit': { id: '41', key: 'openAccount.submit', value: 'Open Account', page: 'openAccount', type: 'label' },
  'transactions.title': { id: '42', key: 'transactions.title', value: 'Transaction History', page: 'transactions', type: 'heading' },
  'transactions.startDate': { id: '43', key: 'transactions.startDate', value: 'Start Date', page: 'transactions', type: 'label' },
  'transactions.endDate': { id: '44', key: 'transactions.endDate', value: 'End Date', page: 'transactions', type: 'label' },
  'transactions.search': { id: '45', key: 'transactions.search', value: 'Search', page: 'transactions', type: 'label' },
};

const EditableContentContext = createContext<EditableContentContextType | undefined>(undefined);

export function EditableContentProvider({ children }: { children: ReactNode }) {
  const [content, setContent] = useState<Record<string, EditableContent>>(defaultContent);
  const [isEditMode, setIsEditMode] = useState(false);

  const setEditMode = useCallback((mode: boolean) => {
    setIsEditMode(mode);
  }, []);

  const updateContent = useCallback((key: string, value: string) => {
    setContent(prev => ({
      ...prev,
      [key]: { ...prev[key], value }
    }));
  }, []);

  const getContent = useCallback((key: string, defaultValue: string) => {
    return content[key]?.value || defaultValue;
  }, [content]);

  return (
    <EditableContentContext.Provider value={{ content, isEditMode, setEditMode, updateContent, getContent }}>
      {children}
    </EditableContentContext.Provider>
  );
}

export function useEditableContent() {
  const context = useContext(EditableContentContext);
  if (context === undefined) {
    throw new Error('useEditableContent must be used within an EditableContentProvider');
  }
  return context;
}

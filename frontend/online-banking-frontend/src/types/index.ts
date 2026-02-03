export interface User {
  username: string;
  customerName: string;
}

export interface Account {
  accountNumber: string;
  accountType: 'Checking' | 'Savings';
  balance: number;
  customerName: string;
}

export interface Transaction {
  transactionNumber: string;
  transactionAmount: number;
  transactionType: string;
  transactionTime: string;
  transactionDate: string;
  fromAccount: string;
  toAccount: string;
}

export interface LoginCredentials {
  username: string;
  password: string;
}

export interface SignUpData {
  username: string;
  password: string;
  confirmPassword: string;
  name: string;
}

export interface DepositWithdrawData {
  accountType: 'Checking' | 'Savings';
  amount: number;
}

export interface TransferData {
  fromAccountType: 'Checking' | 'Savings';
  toAccountType: 'Checking' | 'Savings';
  amount: number;
}

export interface OpenAccountData {
  accountType: 'Checking' | 'Savings';
  userName: string;
  customerName: string;
  accountNumber: string;
  openingDeposit: number;
}

export interface TransactionSearchParams {
  startDate: string;
  endDate: string;
}

export interface AccountOverview {
  checkingAccount: Account | null;
  savingsAccount: Account | null;
}

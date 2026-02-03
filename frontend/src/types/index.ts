export interface User {
  username: string;
  name: string;
  token?: string;
}

export interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

export interface Account {
  accountNumber: string;
  accountType: 'CHECKING' | 'SAVINGS';
  balance: number;
  customerName: string;
  customerId: string;
}

export interface AccountOverview {
  checkingAccount: Account | null;
  savingsAccount: Account | null;
}

export interface Transaction {
  transactionNumber: string;
  transactionType: string;
  transactionAmount: number;
  transactionTime: string;
  transactionDate: string;
  fromAccount: string;
  toAccount: string;
  customerId: string;
}

export interface TransactionSearchParams {
  startDate: string;
  endDate: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  name: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  name: string;
}

export interface DepositRequest {
  accountType: 'CHECKING' | 'SAVINGS';
  amount: number;
}

export interface WithdrawRequest {
  accountType: 'CHECKING' | 'SAVINGS';
  amount: number;
}

export interface TransferRequest {
  fromAccountType: 'CHECKING' | 'SAVINGS';
  toAccountType: 'CHECKING' | 'SAVINGS';
  amount: number;
}

export interface OpenAccountRequest {
  accountType: 'CHECKING' | 'SAVINGS';
  customerName: string;
  accountNumber: string;
  openingDeposit: number;
}

export interface ApiError {
  message: string;
  status: number;
}

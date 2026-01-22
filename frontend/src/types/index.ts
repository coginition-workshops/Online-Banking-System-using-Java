export interface User {
  username: string;
  name: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  name: string;
  message: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
}

export interface AccountOverview {
  checkingAccountNumber: string | null;
  checkingBalance: number | null;
  savingsAccountNumber: string | null;
  savingsBalance: number | null;
  interestRate: number | null;
  customerName: string;
}

export interface Transaction {
  transactionNumber: string;
  transactionType: string;
  transactionAmount: number;
  transactionTime: string;
  transactionDate: string;
  fromAccount: string | null;
  toAccount: string | null;
}

export interface SignUpRequest {
  username: string;
  password: string;
  confirmPassword: string;
  name: string;
}

export interface SignInRequest {
  username: string;
  password: string;
}

export interface OpenAccountRequest {
  openChecking: boolean;
  openSavings: boolean;
  initialDeposit: number;
}

export interface TransactionRequest {
  accountType: string;
  amount: number;
}

export interface TransferRequest {
  fromAccountType: string;
  toAccountType: string;
  amount: number;
}

export interface TransactionSearchRequest {
  startDate: string;
  endDate: string;
}

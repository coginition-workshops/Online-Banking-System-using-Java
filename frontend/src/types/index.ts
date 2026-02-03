export interface User {
  id: string;
  username: string;
  name: string;
  email?: string;
}

export interface Account {
  accountNumber: string;
  accountType: 'checking' | 'savings';
  balance: number;
  customerName: string;
  customerId: string;
  interestRate?: number;
}

export interface Transaction {
  transactionNumber: string;
  transactionAmount: number;
  transactionType: 'deposit' | 'withdraw' | 'transfer';
  transactionTime: string;
  transactionDate: string;
  fromAccount: string;
  toAccount: string;
  customerId: string;
}

export interface EditableContent {
  id: string;
  key: string;
  value: string;
  page: string;
  type: 'label' | 'text' | 'heading';
}

export interface AppConfig {
  siteName: string;
  welcomeMessage: string;
  theme: {
    primaryColor: string;
    secondaryColor: string;
  };
  features: {
    googleLogin: boolean;
    transferEnabled: boolean;
    openAccountEnabled: boolean;
  };
}

import {
  User,
  LoginCredentials,
  SignUpData,
  AccountOverview,
  DepositWithdrawData,
  TransferData,
  OpenAccountData,
  Transaction,
  TransactionSearchParams,
} from '../types';

// API base URL for future backend integration
// const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

interface ApiResponse<T> {
  success: boolean;
  data?: T;
  message?: string;
  user?: User;
}

class MockDataStore {
  private users: Map<string, { password: string; name: string }> = new Map();
  private checkingAccounts: Map<string, { accountNumber: string; balance: number; customerName: string }> = new Map();
  private savingsAccounts: Map<string, { accountNumber: string; balance: number; customerName: string }> = new Map();
  private transactions: Transaction[] = [];

  constructor() {
    this.users.set('demo', { password: 'demo123', name: 'Demo User' });
    this.checkingAccounts.set('demo', { accountNumber: 'CHK-1001', balance: 5000.00, customerName: 'Demo User' });
    this.savingsAccounts.set('demo', { accountNumber: 'SAV-2001', balance: 10000.00, customerName: 'Demo User' });
    this.transactions = [
      {
        transactionNumber: 'TXN-001',
        transactionAmount: 500,
        transactionType: 'Deposit',
        transactionTime: '10:30:00',
        transactionDate: '2026-01-15',
        fromAccount: '',
        toAccount: 'CHK-1001',
      },
      {
        transactionNumber: 'TXN-002',
        transactionAmount: 200,
        transactionType: 'Withdraw',
        transactionTime: '14:45:00',
        transactionDate: '2026-01-20',
        fromAccount: 'SAV-2001',
        toAccount: '',
      },
      {
        transactionNumber: 'TXN-003',
        transactionAmount: 1000,
        transactionType: 'Transfer',
        transactionTime: '09:15:00',
        transactionDate: '2026-01-25',
        fromAccount: 'CHK-1001',
        toAccount: 'SAV-2001',
      },
    ];
  }

  getUser(username: string) {
    return this.users.get(username);
  }

  addUser(username: string, password: string, name: string) {
    if (this.users.has(username)) return false;
    this.users.set(username, { password, name });
    return true;
  }

  getCheckingAccount(username: string) {
    return this.checkingAccounts.get(username);
  }

  getSavingsAccount(username: string) {
    return this.savingsAccounts.get(username);
  }

  openAccount(username: string, data: OpenAccountData) {
    if (data.accountType === 'Checking') {
      if (this.checkingAccounts.has(username)) return false;
      this.checkingAccounts.set(username, {
        accountNumber: data.accountNumber,
        balance: data.openingDeposit,
        customerName: data.customerName,
      });
    } else {
      if (this.savingsAccounts.has(username)) return false;
      this.savingsAccounts.set(username, {
        accountNumber: data.accountNumber,
        balance: data.openingDeposit,
        customerName: data.customerName,
      });
    }
    this.addTransaction({
      transactionNumber: `TXN-${Date.now()}`,
      transactionAmount: data.openingDeposit,
      transactionType: 'Opening Deposit',
      transactionTime: new Date().toLocaleTimeString('en-US', { hour12: false }),
      transactionDate: new Date().toISOString().split('T')[0],
      fromAccount: '',
      toAccount: data.accountNumber,
    });
    return true;
  }

  deposit(username: string, data: DepositWithdrawData) {
    const account = data.accountType === 'Checking' 
      ? this.checkingAccounts.get(username)
      : this.savingsAccounts.get(username);
    if (!account) return false;
    account.balance += data.amount;
    this.addTransaction({
      transactionNumber: `TXN-${Date.now()}`,
      transactionAmount: data.amount,
      transactionType: 'Deposit',
      transactionTime: new Date().toLocaleTimeString('en-US', { hour12: false }),
      transactionDate: new Date().toISOString().split('T')[0],
      fromAccount: '',
      toAccount: account.accountNumber,
    });
    return true;
  }

  withdraw(username: string, data: DepositWithdrawData) {
    const account = data.accountType === 'Checking'
      ? this.checkingAccounts.get(username)
      : this.savingsAccounts.get(username);
    if (!account || account.balance < data.amount) return false;
    account.balance -= data.amount;
    this.addTransaction({
      transactionNumber: `TXN-${Date.now()}`,
      transactionAmount: data.amount,
      transactionType: 'Withdraw',
      transactionTime: new Date().toLocaleTimeString('en-US', { hour12: false }),
      transactionDate: new Date().toISOString().split('T')[0],
      fromAccount: account.accountNumber,
      toAccount: '',
    });
    return true;
  }

  transfer(username: string, data: TransferData) {
    const fromAccount = data.fromAccountType === 'Checking'
      ? this.checkingAccounts.get(username)
      : this.savingsAccounts.get(username);
    const toAccount = data.toAccountType === 'Checking'
      ? this.checkingAccounts.get(username)
      : this.savingsAccounts.get(username);
    if (!fromAccount || !toAccount || fromAccount.balance < data.amount) return false;
    fromAccount.balance -= data.amount;
    toAccount.balance += data.amount;
    this.addTransaction({
      transactionNumber: `TXN-${Date.now()}`,
      transactionAmount: data.amount,
      transactionType: 'Transfer',
      transactionTime: new Date().toLocaleTimeString('en-US', { hour12: false }),
      transactionDate: new Date().toISOString().split('T')[0],
      fromAccount: fromAccount.accountNumber,
      toAccount: toAccount.accountNumber,
    });
    return true;
  }

  addTransaction(transaction: Transaction) {
    this.transactions.push(transaction);
  }

  searchTransactions(params: TransactionSearchParams) {
    return this.transactions.filter(t => {
      const txDate = new Date(t.transactionDate);
      const start = new Date(params.startDate);
      const end = new Date(params.endDate);
      return txDate >= start && txDate <= end;
    });
  }
}

const mockStore = new MockDataStore();

export const authService = {
  async login(credentials: LoginCredentials): Promise<ApiResponse<User>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    const user = mockStore.getUser(credentials.username);
    if (user && user.password === credentials.password) {
      return {
        success: true,
        user: { username: credentials.username, customerName: user.name },
      };
    }
    return { success: false, message: 'Invalid username or password' };
  },

  async signup(data: SignUpData): Promise<ApiResponse<void>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    if (data.password !== data.confirmPassword) {
      return { success: false, message: 'Passwords do not match' };
    }
    const success = mockStore.addUser(data.username, data.password, data.name);
    if (success) {
      return { success: true, message: 'Registration successful' };
    }
    return { success: false, message: 'Username already exists' };
  },
};

export const accountService = {
  async getOverview(username: string): Promise<ApiResponse<AccountOverview>> {
    await new Promise(resolve => setTimeout(resolve, 300));
    const checking = mockStore.getCheckingAccount(username);
    const savings = mockStore.getSavingsAccount(username);
    return {
      success: true,
      data: {
        checkingAccount: checking ? {
          accountNumber: checking.accountNumber,
          accountType: 'Checking',
          balance: checking.balance,
          customerName: checking.customerName,
        } : null,
        savingsAccount: savings ? {
          accountNumber: savings.accountNumber,
          accountType: 'Savings',
          balance: savings.balance,
          customerName: savings.customerName,
        } : null,
      },
    };
  },

  async openAccount(username: string, data: OpenAccountData): Promise<ApiResponse<void>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    const success = mockStore.openAccount(username, data);
    if (success) {
      return { success: true, message: 'Account opened successfully' };
    }
    return { success: false, message: 'Account already exists or invalid data' };
  },

  async deposit(username: string, data: DepositWithdrawData): Promise<ApiResponse<void>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    const success = mockStore.deposit(username, data);
    if (success) {
      return { success: true, message: 'Deposit successful' };
    }
    return { success: false, message: 'Account not found' };
  },

  async withdraw(username: string, data: DepositWithdrawData): Promise<ApiResponse<void>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    const success = mockStore.withdraw(username, data);
    if (success) {
      return { success: true, message: 'Withdrawal successful' };
    }
    return { success: false, message: 'Insufficient funds or account not found' };
  },

  async transfer(username: string, data: TransferData): Promise<ApiResponse<void>> {
    await new Promise(resolve => setTimeout(resolve, 500));
    if (data.fromAccountType === data.toAccountType) {
      return { success: false, message: 'Cannot transfer to the same account' };
    }
    const success = mockStore.transfer(username, data);
    if (success) {
      return { success: true, message: 'Transfer successful' };
    }
    return { success: false, message: 'Insufficient funds or account not found' };
  },
};

export const transactionService = {
  async search(username: string, params: TransactionSearchParams): Promise<ApiResponse<Transaction[]>> {
    await new Promise(resolve => setTimeout(resolve, 300));
    const transactions = mockStore.searchTransactions(params);
    return { success: true, data: transactions };
  },
};

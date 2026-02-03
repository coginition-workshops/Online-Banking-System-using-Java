import {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  AccountOverview,
  Transaction,
  TransactionSearchParams,
  DepositRequest,
  WithdrawRequest,
  TransferRequest,
  OpenAccountRequest,
  ApiError,
} from '@/types';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

class ApiService {
  private token: string | null = null;

  setToken(token: string | null) {
    this.token = token;
  }

  private async request<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<T> {
    const headers: HeadersInit = {
      'Content-Type': 'application/json',
      ...options.headers,
    };

    if (this.token) {
      (headers as Record<string, string>)['Authorization'] = `Bearer ${this.token}`;
    }

    const response = await fetch(`${API_URL}${endpoint}`, {
      ...options,
      headers,
    });

    if (!response.ok) {
      const error: ApiError = {
        message: await response.text() || 'An error occurred',
        status: response.status,
      };
      throw error;
    }

    const text = await response.text();
    return text ? JSON.parse(text) as T : ({} as T);
  }

  async login(credentials: LoginRequest): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    });
  }

  async register(data: RegisterRequest): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async getAccountOverview(): Promise<AccountOverview> {
    return this.request<AccountOverview>('/accounts/overview');
  }

  async deposit(data: DepositRequest): Promise<Transaction> {
    return this.request<Transaction>('/transactions/deposit', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async withdraw(data: WithdrawRequest): Promise<Transaction> {
    return this.request<Transaction>('/transactions/withdraw', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async transfer(data: TransferRequest): Promise<Transaction> {
    return this.request<Transaction>('/transactions/transfer', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async openAccount(data: OpenAccountRequest): Promise<{ message: string }> {
    return this.request<{ message: string }>('/accounts/open', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  }

  async searchTransactions(params: TransactionSearchParams): Promise<Transaction[]> {
    const queryParams = new URLSearchParams({
      startDate: params.startDate,
      endDate: params.endDate,
    });
    return this.request<Transaction[]>(`/transactions?${queryParams}`);
  }

  async getTransactionById(transactionId: string): Promise<Transaction> {
    return this.request<Transaction>(`/transactions/${transactionId}`);
  }
}

export const apiService = new ApiService();
export default apiService;

import {
  ApiResponse,
  AuthResponse,
  SignUpRequest,
  SignInRequest,
  AccountOverview,
  OpenAccountRequest,
  TransactionRequest,
  TransferRequest,
  Transaction,
  TransactionSearchRequest,
} from '@/types';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

async function fetchApi<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<ApiResponse<T>> {
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;

  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...(token && { Authorization: `Bearer ${token}` }),
    ...options.headers,
  };

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  const data = await response.json();
  return data;
}

export const authApi = {
  signUp: (request: SignUpRequest) =>
    fetchApi<AuthResponse>('/auth/signup', {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  signIn: (request: SignInRequest) =>
    fetchApi<AuthResponse>('/auth/signin', {
      method: 'POST',
      body: JSON.stringify(request),
    }),
};

export const accountApi = {
  getOverview: () => fetchApi<AccountOverview>('/accounts/overview'),

  openAccount: (request: OpenAccountRequest) =>
    fetchApi<AccountOverview>('/accounts/open', {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  deposit: (request: TransactionRequest) =>
    fetchApi<AccountOverview>('/accounts/deposit', {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  withdraw: (request: TransactionRequest) =>
    fetchApi<AccountOverview>('/accounts/withdraw', {
      method: 'POST',
      body: JSON.stringify(request),
    }),

  transfer: (request: TransferRequest) =>
    fetchApi<AccountOverview>('/accounts/transfer', {
      method: 'POST',
      body: JSON.stringify(request),
    }),
};

export const transactionApi = {
  getAll: () => fetchApi<Transaction[]>('/transactions'),

  search: (request: TransactionSearchRequest) =>
    fetchApi<Transaction[]>('/transactions/search', {
      method: 'POST',
      body: JSON.stringify(request),
    }),
};

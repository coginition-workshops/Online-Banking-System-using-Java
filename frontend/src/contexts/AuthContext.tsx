'use client';

import React, { createContext, useContext, useState, useCallback, ReactNode, useSyncExternalStore } from 'react';
import { User, AuthState, LoginRequest, RegisterRequest } from '@/types';
import apiService from '@/services/api';

interface AuthContextType extends AuthState {
  login: (credentials: LoginRequest) => Promise<void>;
  register: (data: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

const TOKEN_KEY = 'banking_token';
const USER_KEY = 'banking_user';

function getInitialAuthState(): AuthState {
  if (typeof window === 'undefined') {
    return { user: null, isAuthenticated: false, isLoading: true };
  }
  
  const token = localStorage.getItem(TOKEN_KEY);
  const userStr = localStorage.getItem(USER_KEY);

  if (token && userStr) {
    try {
      const user = JSON.parse(userStr) as User;
      apiService.setToken(token);
      return { user, isAuthenticated: true, isLoading: false };
    } catch {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    }
  }
  return { user: null, isAuthenticated: false, isLoading: false };
}

function subscribeToStorage(callback: () => void) {
  window.addEventListener('storage', callback);
  return () => window.removeEventListener('storage', callback);
}

function getStorageSnapshot(): string {
  if (typeof window === 'undefined') return '';
  return localStorage.getItem(TOKEN_KEY) || '';
}

function getServerSnapshot(): string {
  return '';
}

export function AuthProvider({ children }: { children: ReactNode }) {
  useSyncExternalStore(subscribeToStorage, getStorageSnapshot, getServerSnapshot);
  
  const [state, setState] = useState<AuthState>(getInitialAuthState);

  const login = useCallback(async (credentials: LoginRequest) => {
    const response = await apiService.login(credentials);
    const user: User = {
      username: response.username,
      name: response.name,
      token: response.token,
    };

    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    apiService.setToken(response.token);

    setState({
      user,
      isAuthenticated: true,
      isLoading: false,
    });
  }, []);

  const register = useCallback(async (data: RegisterRequest) => {
    const response = await apiService.register(data);
    const user: User = {
      username: response.username,
      name: response.name,
      token: response.token,
    };

    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    apiService.setToken(response.token);

    setState({
      user,
      isAuthenticated: true,
      isLoading: false,
    });
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    apiService.setToken(null);

    setState({
      user: null,
      isAuthenticated: false,
      isLoading: false,
    });
  }, []);

  return (
    <AuthContext.Provider value={{ ...state, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}

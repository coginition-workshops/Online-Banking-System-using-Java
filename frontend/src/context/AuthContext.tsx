'use client';

import React, { createContext, useContext, useState, ReactNode, useSyncExternalStore, useCallback } from 'react';
import { User } from '@/types';

interface AuthContextType {
  user: User | null;
  token: string | null;
  login: (token: string, user: User) => void;
  logout: () => void;
  isAuthenticated: boolean;
  isLoading: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

let listeners: Array<() => void> = [];

function emitChange() {
  for (const listener of listeners) {
    listener();
  }
}

function subscribeToAuth(callback: () => void) {
  listeners = [...listeners, callback];
  return () => {
    listeners = listeners.filter(l => l !== callback);
  };
}

function getAuthSnapshot(): string {
  if (typeof window === 'undefined') {
    return JSON.stringify({ token: null, user: null, isLoading: true });
  }
  const storedToken = localStorage.getItem('token');
  const storedUser = localStorage.getItem('user');
  return JSON.stringify({
    token: storedToken,
    user: storedUser ? JSON.parse(storedUser) : null,
    isLoading: false,
  });
}

function getServerSnapshot(): string {
  return JSON.stringify({ token: null, user: null, isLoading: true });
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const authSnapshot = useSyncExternalStore(subscribeToAuth, getAuthSnapshot, getServerSnapshot);
  const storedAuth = JSON.parse(authSnapshot);
  
  const [user, setUser] = useState<User | null>(storedAuth.user);
  const [token, setToken] = useState<string | null>(storedAuth.token);

  const login = useCallback((newToken: string, newUser: User) => {
    localStorage.setItem('token', newToken);
    localStorage.setItem('user', JSON.stringify(newUser));
    setToken(newToken);
    setUser(newUser);
    emitChange();
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
    emitChange();
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        login,
        logout,
        isAuthenticated: !!token,
        isLoading: storedAuth.isLoading,
      }}
    >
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

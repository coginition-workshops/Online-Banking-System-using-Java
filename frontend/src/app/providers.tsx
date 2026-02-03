'use client';

import React from 'react';
import { AuthProvider } from '@/context/AuthContext';
import { AccountProvider } from '@/context/AccountContext';
import { EditableContentProvider } from '@/context/EditableContentContext';

export function Providers({ children }: { children: React.ReactNode }) {
  return (
    <EditableContentProvider>
      <AuthProvider>
        <AccountProvider>
          {children}
        </AccountProvider>
      </AuthProvider>
    </EditableContentProvider>
  );
}

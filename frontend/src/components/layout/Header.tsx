'use client';

import React from 'react';
import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import { useEditableContent } from '@/context/EditableContentContext';
import { EditableText } from '@/components/ui/EditableText';
import { LogOut, Settings, Pencil } from 'lucide-react';

export function Header() {
  const { user, isAuthenticated, logout } = useAuth();
  const { isEditMode, setEditMode } = useEditableContent();

  return (
    <header className="bg-blue-700 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          <div className="flex items-center">
            <Link href="/" className="flex items-center">
              <span className="text-2xl font-bold">
                <EditableText contentKey="site.name" defaultValue="Bank of Java" className="text-white" />
              </span>
            </Link>
          </div>
          
          <div className="flex items-center gap-4">
            {isAuthenticated && (
              <>
                <button
                  onClick={() => setEditMode(!isEditMode)}
                  className={`flex items-center gap-2 px-3 py-1.5 rounded-lg transition-colors ${
                    isEditMode ? 'bg-yellow-500 text-black' : 'bg-blue-600 hover:bg-blue-500'
                  }`}
                  title={isEditMode ? 'Exit Edit Mode' : 'Enter Edit Mode'}
                >
                  <Pencil size={16} />
                  {isEditMode ? 'Editing' : 'Edit'}
                </button>
                
                <Link
                  href="/admin"
                  className="flex items-center gap-2 px-3 py-1.5 bg-blue-600 hover:bg-blue-500 rounded-lg transition-colors"
                >
                  <Settings size={16} />
                  Admin
                </Link>
                
                <span className="text-sm">
                  Welcome, {user?.name}
                </span>
                
                <button
                  onClick={logout}
                  className="flex items-center gap-2 px-3 py-1.5 bg-red-600 hover:bg-red-500 rounded-lg transition-colors"
                >
                  <LogOut size={16} />
                  <EditableText contentKey="nav.logout" defaultValue="Logout" className="text-white" />
                </button>
              </>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}

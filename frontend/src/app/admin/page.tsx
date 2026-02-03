'use client';

import React, { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { useEditableContent } from '@/context/EditableContentContext';
import { Card, CardHeader, CardContent } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Save, Pencil, X } from 'lucide-react';

export default function AdminPage() {
  const { content, updateContent, isEditMode, setEditMode } = useEditableContent();
  const [editingKey, setEditingKey] = useState<string | null>(null);
  const [editValue, setEditValue] = useState('');

  const groupedContent = Object.values(content).reduce((acc, item) => {
    if (!acc[item.page]) {
      acc[item.page] = [];
    }
    acc[item.page].push(item);
    return acc;
  }, {} as Record<string, typeof content[string][]>);

  const handleEdit = (key: string, value: string) => {
    setEditingKey(key);
    setEditValue(value);
  };

  const handleSave = (key: string) => {
    updateContent(key, editValue);
    setEditingKey(null);
    setEditValue('');
  };

  const handleCancel = () => {
    setEditingKey(null);
    setEditValue('');
  };

  const pageLabels: Record<string, string> = {
    global: 'Global Settings',
    login: 'Login Page',
    signup: 'Sign Up Page',
    nav: 'Navigation',
    overview: 'Account Overview',
    deposit: 'Deposit Page',
    withdraw: 'Withdraw Page',
    transfer: 'Transfer Page',
    openAccount: 'Open Account Page',
    transactions: 'Transactions Page'
  };

  return (
    <DashboardLayout>
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-bold text-gray-900">Admin Settings</h1>
          <Button
            variant={isEditMode ? 'danger' : 'primary'}
            onClick={() => setEditMode(!isEditMode)}
          >
            {isEditMode ? 'Exit Edit Mode' : 'Enable Edit Mode'}
          </Button>
        </div>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Content Management</h2>
            <p className="text-sm text-gray-500 mt-1">
              Manage all editable labels and text content across the application.
              {isEditMode && ' You can also click the edit icon next to any text on the pages to edit inline.'}
            </p>
          </CardHeader>
          <CardContent>
            <div className="space-y-8">
              {Object.entries(groupedContent).map(([page, items]) => (
                <div key={page}>
                  <h3 className="text-md font-semibold text-gray-700 mb-3 pb-2 border-b">
                    {pageLabels[page] || page}
                  </h3>
                  <div className="space-y-3">
                    {items.map((item) => (
                      <div key={item.key} className="flex items-center gap-4 p-3 bg-gray-50 rounded-lg">
                        <div className="flex-1">
                          <label className="block text-xs font-medium text-gray-500 mb-1">
                            {item.key}
                          </label>
                          {editingKey === item.key ? (
                            <div className="flex items-center gap-2">
                              <Input
                                value={editValue}
                                onChange={(e) => setEditValue(e.target.value)}
                                className="flex-1"
                                autoFocus
                              />
                              <Button
                                size="sm"
                                onClick={() => handleSave(item.key)}
                              >
                                <Save size={14} />
                              </Button>
                              <Button
                                size="sm"
                                variant="secondary"
                                onClick={handleCancel}
                              >
                                <X size={14} />
                              </Button>
                            </div>
                          ) : (
                            <div className="flex items-center justify-between">
                              <span className="text-sm text-gray-900">{item.value}</span>
                              <Button
                                size="sm"
                                variant="outline"
                                onClick={() => handleEdit(item.key, item.value)}
                              >
                                <Pencil size={14} className="mr-1" />
                                Edit
                              </Button>
                            </div>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-800">Application Configuration</h2>
            <p className="text-sm text-gray-500 mt-1">
              Configure application-wide settings and features.
            </p>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="p-4 bg-gray-50 rounded-lg">
                <h4 className="font-medium text-gray-800 mb-2">Authentication</h4>
                <div className="space-y-2">
                  <label className="flex items-center gap-2">
                    <input type="checkbox" defaultChecked className="rounded" />
                    <span className="text-sm text-gray-600">Enable Google Login</span>
                  </label>
                  <label className="flex items-center gap-2">
                    <input type="checkbox" defaultChecked className="rounded" />
                    <span className="text-sm text-gray-600">Allow User Registration</span>
                  </label>
                </div>
              </div>

              <div className="p-4 bg-gray-50 rounded-lg">
                <h4 className="font-medium text-gray-800 mb-2">Features</h4>
                <div className="space-y-2">
                  <label className="flex items-center gap-2">
                    <input type="checkbox" defaultChecked className="rounded" />
                    <span className="text-sm text-gray-600">Enable Transfers</span>
                  </label>
                  <label className="flex items-center gap-2">
                    <input type="checkbox" defaultChecked className="rounded" />
                    <span className="text-sm text-gray-600">Enable Open Account</span>
                  </label>
                </div>
              </div>

              <div className="p-4 bg-gray-50 rounded-lg">
                <h4 className="font-medium text-gray-800 mb-2">Theme Colors</h4>
                <div className="space-y-2">
                  <div className="flex items-center gap-2">
                    <label className="text-sm text-gray-600 w-24">Primary:</label>
                    <input type="color" defaultValue="#1d4ed8" className="h-8 w-16 rounded" />
                  </div>
                  <div className="flex items-center gap-2">
                    <label className="text-sm text-gray-600 w-24">Secondary:</label>
                    <input type="color" defaultValue="#4b5563" className="h-8 w-16 rounded" />
                  </div>
                </div>
              </div>

              <div className="p-4 bg-gray-50 rounded-lg">
                <h4 className="font-medium text-gray-800 mb-2">Limits</h4>
                <div className="space-y-2">
                  <div className="flex items-center gap-2">
                    <label className="text-sm text-gray-600 w-32">Max Withdrawal:</label>
                    <Input type="number" defaultValue="10000" className="w-32" />
                  </div>
                  <div className="flex items-center gap-2">
                    <label className="text-sm text-gray-600 w-32">Max Transfer:</label>
                    <Input type="number" defaultValue="50000" className="w-32" />
                  </div>
                </div>
              </div>
            </div>

            <div className="mt-6 flex justify-end">
              <Button>Save Configuration</Button>
            </div>
          </CardContent>
        </Card>
      </div>
    </DashboardLayout>
  );
}

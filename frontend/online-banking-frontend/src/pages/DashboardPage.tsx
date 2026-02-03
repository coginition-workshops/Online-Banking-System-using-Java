import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '../components/ui/tabs';
import { Button } from '../components/ui/button';
import { Building2, LogOut } from 'lucide-react';
import { AccountOverview } from '../components/AccountOverview';
import { OpenAccountForm } from '../components/OpenAccountForm';
import { DepositForm } from '../components/DepositForm';
import { WithdrawForm } from '../components/WithdrawForm';
import { TransferForm } from '../components/TransferForm';
import { TransactionSearch } from '../components/TransactionSearch';

export function DashboardPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('overview');
  const [refreshKey, setRefreshKey] = useState(0);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const handleTransactionComplete = () => {
    setRefreshKey(prev => prev + 1);
  };

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      <header className="bg-indigo-700 text-white py-4 px-6 shadow-lg">
        <div className="flex items-center justify-between max-w-7xl mx-auto">
          <div className="flex items-center gap-3">
            <Building2 className="h-8 w-8" />
            <h1 className="text-2xl font-bold">Bank of Java</h1>
          </div>
          <div className="flex items-center gap-4">
            <span className="text-indigo-200">
              Welcome, <span className="text-white font-medium">{user?.customerName}</span>
            </span>
            <Button
              variant="ghost"
              size="sm"
              onClick={handleLogout}
              className="text-white hover:bg-indigo-600"
            >
              <LogOut className="h-4 w-4 mr-2" />
              Logout
            </Button>
          </div>
        </div>
      </header>

      <main className="flex-1 p-6">
        <div className="max-w-7xl mx-auto">
          <div className="bg-white rounded-lg shadow-sm p-6">
            <h2 className="text-xl font-semibold text-gray-800 mb-6">
              Welcome to your account dashboard
            </h2>

            <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full">
              <TabsList className="grid w-full grid-cols-6 mb-6">
                <TabsTrigger value="overview">Account Overview</TabsTrigger>
                <TabsTrigger value="open">Open Account</TabsTrigger>
                <TabsTrigger value="deposit">Deposit</TabsTrigger>
                <TabsTrigger value="withdraw">Withdraw</TabsTrigger>
                <TabsTrigger value="transfer">Transfer</TabsTrigger>
                <TabsTrigger value="transactions">Inquire Transactions</TabsTrigger>
              </TabsList>

              <TabsContent value="overview">
                <AccountOverview key={refreshKey} />
              </TabsContent>

              <TabsContent value="open">
                <OpenAccountForm onSuccess={handleTransactionComplete} />
              </TabsContent>

              <TabsContent value="deposit">
                <DepositForm onSuccess={handleTransactionComplete} />
              </TabsContent>

              <TabsContent value="withdraw">
                <WithdrawForm onSuccess={handleTransactionComplete} />
              </TabsContent>

              <TabsContent value="transfer">
                <TransferForm onSuccess={handleTransactionComplete} />
              </TabsContent>

              <TabsContent value="transactions">
                <TransactionSearch />
              </TabsContent>
            </Tabs>
          </div>
        </div>
      </main>

      <footer className="bg-gray-100 py-4 text-center text-sm text-gray-600">
        <p>Bank of Java - Online Banking System</p>
      </footer>
    </div>
  );
}

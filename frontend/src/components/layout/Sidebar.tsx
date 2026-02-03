'use client';

import React from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { EditableText } from '@/components/ui/EditableText';
import { 
  LayoutDashboard, 
  PlusCircle, 
  ArrowDownCircle, 
  ArrowUpCircle, 
  ArrowLeftRight, 
  History 
} from 'lucide-react';

const navItems = [
  { href: '/dashboard', icon: LayoutDashboard, contentKey: 'nav.overview', defaultLabel: 'Account Overview' },
  { href: '/dashboard/open-account', icon: PlusCircle, contentKey: 'nav.openAccount', defaultLabel: 'Open Account' },
  { href: '/dashboard/deposit', icon: ArrowDownCircle, contentKey: 'nav.deposit', defaultLabel: 'Deposit' },
  { href: '/dashboard/withdraw', icon: ArrowUpCircle, contentKey: 'nav.withdraw', defaultLabel: 'Withdraw' },
  { href: '/dashboard/transfer', icon: ArrowLeftRight, contentKey: 'nav.transfer', defaultLabel: 'Transfer' },
  { href: '/dashboard/transactions', icon: History, contentKey: 'nav.transactions', defaultLabel: 'Transactions' },
];

export function Sidebar() {
  const pathname = usePathname();

  return (
    <aside className="w-64 bg-gray-800 text-white min-h-screen">
      <nav className="p-4">
        <ul className="space-y-2">
          {navItems.map((item) => {
            const isActive = pathname === item.href;
            const Icon = item.icon;
            
            return (
              <li key={item.href}>
                <Link
                  href={item.href}
                  className={`flex items-center gap-3 px-4 py-3 rounded-lg transition-colors ${
                    isActive 
                      ? 'bg-blue-600 text-white' 
                      : 'text-gray-300 hover:bg-gray-700 hover:text-white'
                  }`}
                >
                  <Icon size={20} />
                  <EditableText 
                    contentKey={item.contentKey} 
                    defaultValue={item.defaultLabel} 
                    className={isActive ? 'text-white' : 'text-gray-300'}
                  />
                </Link>
              </li>
            );
          })}
        </ul>
      </nav>
    </aside>
  );
}

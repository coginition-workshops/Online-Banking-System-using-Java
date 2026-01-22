'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

const tabs = [
  { name: 'Account Overview', href: '/dashboard' },
  { name: 'Open Account', href: '/dashboard/open-account' },
  { name: 'Deposit', href: '/dashboard/deposit' },
  { name: 'Withdraw', href: '/dashboard/withdraw' },
  { name: 'Transfer', href: '/dashboard/transfer' },
  { name: 'Transactions', href: '/dashboard/transactions' },
];

export default function DashboardTabs() {
  const pathname = usePathname();

  return (
    <div className="border-b border-gray-200">
      <nav className="-mb-px flex space-x-8" aria-label="Tabs">
        {tabs.map((tab) => {
          const isActive = pathname === tab.href;
          return (
            <Link
              key={tab.name}
              href={tab.href}
              className={`
                whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm transition-colors
                ${
                  isActive
                    ? 'border-blue-500 text-blue-600'
                    : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                }
              `}
            >
              {tab.name}
            </Link>
          );
        })}
      </nav>
    </div>
  );
}

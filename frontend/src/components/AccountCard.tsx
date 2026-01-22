interface AccountCardProps {
  title: string;
  accountNumber: string | null;
  balance: number | null;
  interestRate?: number | null;
}

export default function AccountCard({
  title,
  accountNumber,
  balance,
  interestRate,
}: AccountCardProps) {
  if (!accountNumber) {
    return (
      <div className="bg-gray-100 rounded-lg p-6 border-2 border-dashed border-gray-300">
        <h3 className="text-lg font-semibold text-gray-500">{title}</h3>
        <p className="text-gray-400 mt-2">No account opened</p>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-lg shadow-md p-6 border border-gray-200">
      <h3 className="text-lg font-semibold text-gray-800">{title}</h3>
      <p className="text-sm text-gray-500 mt-1">
        Account: ****{accountNumber.slice(-4)}
      </p>
      <p className="text-3xl font-bold text-blue-600 mt-4">
        ${balance?.toFixed(2) ?? '0.00'}
      </p>
      {interestRate !== undefined && interestRate !== null && (
        <p className="text-sm text-green-600 mt-2">
          Interest Rate: {interestRate}%
        </p>
      )}
    </div>
  );
}

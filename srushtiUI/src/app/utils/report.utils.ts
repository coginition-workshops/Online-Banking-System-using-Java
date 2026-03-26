export interface CategoryBreakdown {
  category: string;
  count: number;
  amount: number;
}

export interface PaymentMethodBreakdown {
  method: string;
  count: number;
  amount: number;
}

export function buildCategoryBreakdown(
  items: { category: string; totalAmount: number }[]
): CategoryBreakdown[] {
  const map = new Map<string, { count: number; amount: number }>();
  items.forEach(item => {
    const existing = map.get(item.category) || { count: 0, amount: 0 };
    map.set(item.category, {
      count: existing.count + 1,
      amount: existing.amount + item.totalAmount
    });
  });
  return Array.from(map.entries()).map(([category, data]) => ({ category, ...data }));
}

export function buildPaymentMethodBreakdown(
  items: { paymentMethod: string; totalAmount: number }[]
): PaymentMethodBreakdown[] {
  const map = new Map<string, { count: number; amount: number }>();
  items.forEach(item => {
    const existing = map.get(item.paymentMethod) || { count: 0, amount: 0 };
    map.set(item.paymentMethod, {
      count: existing.count + 1,
      amount: existing.amount + item.totalAmount
    });
  });
  return Array.from(map.entries()).map(([method, data]) => ({ method, ...data }));
}

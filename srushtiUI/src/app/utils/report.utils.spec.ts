import { buildCategoryBreakdown, buildPaymentMethodBreakdown } from './report.utils';

describe('Report Utils', () => {
  describe('buildCategoryBreakdown', () => {
    it('should return empty array for empty input', () => {
      const result = buildCategoryBreakdown([]);
      expect(result).toEqual([]);
    });

    it('should group items by category', () => {
      const items = [
        { category: 'Electronics', totalAmount: 1000 },
        { category: 'Electronics', totalAmount: 2000 },
        { category: 'Furniture', totalAmount: 500 }
      ];
      const result = buildCategoryBreakdown(items);
      expect(result.length).toBe(2);

      const electronics = result.find(r => r.category === 'Electronics');
      expect(electronics).toBeTruthy();
      expect(electronics!.count).toBe(2);
      expect(electronics!.amount).toBe(3000);

      const furniture = result.find(r => r.category === 'Furniture');
      expect(furniture).toBeTruthy();
      expect(furniture!.count).toBe(1);
      expect(furniture!.amount).toBe(500);
    });

    it('should handle single item', () => {
      const items = [{ category: 'Books', totalAmount: 100 }];
      const result = buildCategoryBreakdown(items);
      expect(result.length).toBe(1);
      expect(result[0].category).toBe('Books');
      expect(result[0].count).toBe(1);
      expect(result[0].amount).toBe(100);
    });
  });

  describe('buildPaymentMethodBreakdown', () => {
    it('should return empty array for empty input', () => {
      const result = buildPaymentMethodBreakdown([]);
      expect(result).toEqual([]);
    });

    it('should group items by payment method', () => {
      const items = [
        { paymentMethod: 'Cash', totalAmount: 1000 },
        { paymentMethod: 'Cash', totalAmount: 2000 },
        { paymentMethod: 'Credit Card', totalAmount: 5000 }
      ];
      const result = buildPaymentMethodBreakdown(items);
      expect(result.length).toBe(2);

      const cash = result.find(r => r.method === 'Cash');
      expect(cash).toBeTruthy();
      expect(cash!.count).toBe(2);
      expect(cash!.amount).toBe(3000);

      const card = result.find(r => r.method === 'Credit Card');
      expect(card).toBeTruthy();
      expect(card!.count).toBe(1);
      expect(card!.amount).toBe(5000);
    });
  });
});

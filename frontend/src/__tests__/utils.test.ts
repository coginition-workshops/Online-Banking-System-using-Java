import { formatCurrency, formatDate, maskAccountNumber } from '@/lib/utils';

describe('Utility Functions', () => {
  describe('formatCurrency', () => {
    it('formats positive amounts correctly', () => {
      expect(formatCurrency(100)).toBe('$100.00');
      expect(formatCurrency(1234.56)).toBe('$1,234.56');
      expect(formatCurrency(0)).toBe('$0.00');
    });

    it('formats negative amounts correctly', () => {
      expect(formatCurrency(-100)).toBe('-$100.00');
    });
  });

  describe('formatDate', () => {
    it('formats date strings correctly', () => {
      const result = formatDate('2024-01-15');
      expect(result).toContain('Jan');
      expect(result).toContain('15');
      expect(result).toContain('2024');
    });
  });

  describe('maskAccountNumber', () => {
    it('masks account numbers showing only last 4 digits', () => {
      expect(maskAccountNumber('1234567890')).toBe('****7890');
      expect(maskAccountNumber('123456')).toBe('****3456');
    });

    it('returns original for short account numbers', () => {
      expect(maskAccountNumber('123')).toBe('123');
      expect(maskAccountNumber('')).toBe('');
    });
  });
});

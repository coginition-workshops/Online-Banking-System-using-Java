import { TestBed } from '@angular/core/testing';
import { SalesService } from './sales.service';

describe('SalesService', () => {
  let service: SalesService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SalesService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return initial sales data', (done) => {
    service.getSalesData().subscribe(data => {
      expect(data.length).toBe(3);
      expect(data[0].productName).toBe('Laptop');
      done();
    });
  });

  it('should add new sales data with auto-calculated totalAmount', (done) => {
    service.addSalesData({
      productName: 'Mouse',
      category: 'Electronics',
      quantity: 10,
      unitPrice: 500,
      customerName: 'Test Customer',
      salesDate: '2026-03-20',
      paymentMethod: 'Cash',
      remarks: 'Test'
    }).subscribe(sale => {
      expect(sale.totalAmount).toBe(5000);
      expect(sale.id).toBe(4);
      expect(sale.productName).toBe('Mouse');
      done();
    });
  });

  it('should delete sales data', (done) => {
    service.deleteSalesData(1).subscribe(result => {
      expect(result).toBeTrue();
      service.getSalesData().subscribe(data => {
        expect(data.find(s => s.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate sales report', (done) => {
    service.getSalesReport().subscribe(report => {
      expect(report.totalSales).toBe(3);
      expect(report.totalRevenue).toBe(355000);
      expect(report.categoryBreakdown.length).toBeGreaterThan(0);
      expect(report.paymentMethodBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });

  it('should have correct category breakdown', (done) => {
    service.getSalesReport().subscribe(report => {
      const electronics = report.categoryBreakdown.find(c => c.category === 'Electronics');
      expect(electronics).toBeTruthy();
      expect(electronics!.count).toBe(2);
      expect(electronics!.amount).toBe(270000);
      done();
    });
  });
});

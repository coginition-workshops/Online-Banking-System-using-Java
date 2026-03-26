import { TestBed } from '@angular/core/testing';
import { SalesReturnService } from './sales-return.service';

describe('SalesReturnService', () => {
  let service: SalesReturnService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SalesReturnService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return initial return data', (done) => {
    service.getReturnData().subscribe(data => {
      expect(data.length).toBe(2);
      expect(data[0].productName).toBe('Laptop');
      expect(data[0].reason).toBe('Defective product');
      done();
    });
  });

  it('should add new return data with auto-calculated totalAmount', (done) => {
    service.addReturnData({
      productName: 'Printer',
      category: 'Electronics',
      quantity: 1,
      unitPrice: 15000,
      customerName: 'Test Customer',
      returnDate: '2026-03-20',
      reason: 'Not working',
      refundMethod: 'Cash',
      remarks: 'Test return'
    }).subscribe(returnItem => {
      expect(returnItem.totalAmount).toBe(15000);
      expect(returnItem.id).toBe(3);
      done();
    });
  });

  it('should delete return data', (done) => {
    service.deleteReturnData(1).subscribe(result => {
      expect(result).toBeTrue();
      service.getReturnData().subscribe(data => {
        expect(data.find(r => r.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate return report', (done) => {
    service.getReturnReport().subscribe(report => {
      expect(report.totalReturns).toBe(2);
      expect(report.totalRefundAmount).toBe(62000);
      expect(report.categoryBreakdown.length).toBeGreaterThan(0);
      expect(report.refundMethodBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });
});

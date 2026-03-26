import { TestBed } from '@angular/core/testing';
import { PurchaseReturnService } from './purchase-return.service';

describe('PurchaseReturnService', () => {
  let service: PurchaseReturnService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PurchaseReturnService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return initial return data', (done) => {
    service.getReturnData().subscribe(data => {
      expect(data.length).toBe(2);
      expect(data[0].productName).toBe('Raw Material A');
      expect(data[0].reason).toBe('Quality issue');
      done();
    });
  });

  it('should add new return data with auto-calculated totalAmount', (done) => {
    service.addReturnData({
      productName: 'Packaging Material',
      category: 'Packaging',
      quantity: 20,
      unitPrice: 50,
      supplierName: 'Test Supplier',
      returnDate: '2026-03-20',
      reason: 'Damaged',
      refundMethod: 'Bank Transfer',
      remarks: 'Test return'
    }).subscribe(returnItem => {
      expect(returnItem.totalAmount).toBe(1000);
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
      expect(report.totalRefundAmount).toBe(12500);
      expect(report.categoryBreakdown.length).toBeGreaterThan(0);
      expect(report.refundMethodBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });
});

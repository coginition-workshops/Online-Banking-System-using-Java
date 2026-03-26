import { TestBed } from '@angular/core/testing';
import { PurchaseService } from './purchase.service';

describe('PurchaseService', () => {
  let service: PurchaseService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PurchaseService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return initial purchase data', (done) => {
    service.getPurchaseData().subscribe(data => {
      expect(data.length).toBe(3);
      expect(data[0].productName).toBe('Raw Material A');
      done();
    });
  });

  it('should add new purchase data with auto-calculated totalAmount', (done) => {
    service.addPurchaseData({
      productName: 'New Material',
      category: 'Raw Materials',
      quantity: 50,
      unitPrice: 200,
      supplierName: 'Test Supplier',
      purchaseDate: '2026-03-20',
      paymentMethod: 'Cash',
      remarks: 'Test'
    }).subscribe(purchase => {
      expect(purchase.totalAmount).toBe(10000);
      expect(purchase.id).toBe(4);
      done();
    });
  });

  it('should delete purchase data', (done) => {
    service.deletePurchaseData(1).subscribe(result => {
      expect(result).toBeTrue();
      service.getPurchaseData().subscribe(data => {
        expect(data.find(p => p.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate purchase report', (done) => {
    service.getPurchaseReport().subscribe(report => {
      expect(report.totalPurchases).toBe(3);
      expect(report.totalExpenditure).toBe(105000);
      expect(report.categoryBreakdown.length).toBeGreaterThan(0);
      expect(report.paymentMethodBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });
});

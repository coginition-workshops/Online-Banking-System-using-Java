import { TestBed } from '@angular/core/testing';
import { StockService } from './stock.service';

describe('StockService', () => {
  let service: StockService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(StockService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return initial stock data with 4 items', (done) => {
    service.getStockData().subscribe(data => {
      expect(data.length).toBe(4);
      expect(data[0].productName).toBe('Laptop');
      expect(data[0].category).toBe('Electronics');
      done();
    });
  });

  it('should add new stock data with auto-calculated totalValue', (done) => {
    service.addStockData({
      productName: 'Keyboard',
      category: 'Electronics',
      quantity: 25,
      unitPrice: 1500,
      supplierName: 'KeyTech Solutions',
      location: 'Store Front',
      stockDate: '2026-03-25',
      status: 'In Stock',
      remarks: 'Wireless'
    }).subscribe(stock => {
      expect(stock.totalValue).toBe(37500);
      expect(stock.id).toBe(5);
      expect(stock.productName).toBe('Keyboard');
      done();
    });
  });

  it('should delete stock data', (done) => {
    service.deleteStockData(1).subscribe(result => {
      expect(result).toBeTrue();
      service.getStockData().subscribe(data => {
        expect(data.find(s => s.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate stock report with correct totals', (done) => {
    service.getStockReport().subscribe(report => {
      expect(report.totalItems).toBe(4);
      expect(report.totalValue).toBe(3282500);
      expect(report.totalQuantity).toBe(175);
      done();
    });
  });

  it('should have category breakdown in stock report', (done) => {
    service.getStockReport().subscribe(report => {
      expect(report.categoryBreakdown.length).toBeGreaterThan(0);
      const electronics = report.categoryBreakdown.find(c => c.category === 'Electronics');
      expect(electronics).toBeTruthy();
      expect(electronics!.count).toBe(2);
      done();
    });
  });

  it('should have location breakdown in stock report', (done) => {
    service.getStockReport().subscribe(report => {
      expect(report.locationBreakdown.length).toBeGreaterThan(0);
      const warehouseA = report.locationBreakdown.find(l => l.location === 'Warehouse A');
      expect(warehouseA).toBeTruthy();
      expect(warehouseA!.count).toBe(2);
      done();
    });
  });

  it('should have status breakdown in stock report', (done) => {
    service.getStockReport().subscribe(report => {
      expect(report.statusBreakdown.length).toBeGreaterThan(0);
      const inStock = report.statusBreakdown.find(s => s.status === 'In Stock');
      expect(inStock).toBeTruthy();
      done();
    });
  });

  it('should update stock list reactively after add', (done) => {
    let callCount = 0;
    service.getStockData().subscribe(data => {
      callCount++;
      if (callCount === 2) {
        expect(data.length).toBe(5);
        done();
      }
    });
    service.addStockData({
      productName: 'Mouse',
      category: 'Electronics',
      quantity: 100,
      unitPrice: 300,
      supplierName: 'TechWorld',
      location: 'Warehouse A',
      stockDate: '2026-03-25',
      status: 'In Stock',
      remarks: ''
    }).subscribe();
  });
});

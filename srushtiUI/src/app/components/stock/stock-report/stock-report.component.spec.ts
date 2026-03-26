import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StockReportComponent } from './stock-report.component';
import { StockService } from '../../../services/stock.service';
import { of } from 'rxjs';

describe('StockReportComponent', () => {
  let component: StockReportComponent;
  let fixture: ComponentFixture<StockReportComponent>;

  const mockReport = {
    totalItems: 4,
    totalValue: 3282500,
    totalQuantity: 175,
    categoryBreakdown: [
      { category: 'Electronics', count: 2, amount: 2250000 },
      { category: 'Furniture', count: 1, amount: 1020000 }
    ],
    locationBreakdown: [
      { location: 'Warehouse A', count: 2, amount: 2262500 },
      { location: 'Warehouse B', count: 1, amount: 1020000 }
    ],
    statusBreakdown: [
      { status: 'In Stock', count: 2, amount: 3270000 },
      { status: 'Low Stock', count: 1, amount: 12500 }
    ]
  };

  beforeEach(async () => {
    const mockStockService = {
      getStockReport: () => of(mockReport)
    };

    await TestBed.configureTestingModule({
      imports: [StockReportComponent],
      providers: [
        { provide: StockService, useValue: mockStockService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(StockReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load report data on init', () => {
    expect(component.totalItems).toBe(4);
    expect(component.totalValue).toBe(3282500);
    expect(component.totalQuantity).toBe(175);
  });

  it('should have category breakdown', () => {
    expect(component.categoryBreakdown.length).toBe(2);
    expect(component.categoryBreakdown[0].category).toBe('Electronics');
  });

  it('should have location breakdown', () => {
    expect(component.locationBreakdown.length).toBe(2);
    expect(component.locationBreakdown[0].location).toBe('Warehouse A');
  });

  it('should have status breakdown', () => {
    expect(component.statusBreakdown.length).toBe(2);
    expect(component.statusBreakdown[0].status).toBe('In Stock');
  });

  it('should calculate percentage correctly', () => {
    expect(component.getPercentage(50, 100)).toBe(50);
    expect(component.getPercentage(0, 100)).toBe(0);
    expect(component.getPercentage(50, 0)).toBe(0);
  });

  it('should return correct status class', () => {
    expect(component.getStatusClass('In Stock')).toBe('status-in-stock');
    expect(component.getStatusClass('Low Stock')).toBe('status-low-stock');
    expect(component.getStatusClass('Out of Stock')).toBe('status-out-of-stock');
    expect(component.getStatusClass('Reserved')).toBe('status-reserved');
    expect(component.getStatusClass('Unknown')).toBe('');
  });
});

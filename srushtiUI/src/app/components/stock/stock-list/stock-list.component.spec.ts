import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StockListComponent } from './stock-list.component';
import { StockService } from '../../../services/stock.service';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('StockListComponent', () => {
  let component: StockListComponent;
  let fixture: ComponentFixture<StockListComponent>;
  let routerSpy: jasmine.SpyObj<Router>;

  const mockStockData = [
    { id: 1, productName: 'Laptop', category: 'Electronics', quantity: 50, unitPrice: 45000, totalValue: 2250000, supplierName: 'TechWorld', location: 'Warehouse A', stockDate: '2026-03-01', status: 'In Stock', remarks: '' },
    { id: 2, productName: 'Office Chair', category: 'Furniture', quantity: 120, unitPrice: 8500, totalValue: 1020000, supplierName: 'FurniCraft', location: 'Warehouse B', stockDate: '2026-03-05', status: 'In Stock', remarks: '' },
    { id: 3, productName: 'Printer Ink', category: 'Stationery', quantity: 5, unitPrice: 2500, totalValue: 12500, supplierName: 'PrintSupply', location: 'Warehouse A', stockDate: '2026-03-10', status: 'Low Stock', remarks: '' }
  ];

  beforeEach(async () => {
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    const mockStockService = {
      getStockData: () => of(mockStockData),
      deleteStockData: (id: number) => of(true)
    };

    await TestBed.configureTestingModule({
      imports: [StockListComponent, FormsModule],
      providers: [
        { provide: StockService, useValue: mockStockService },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(StockListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load stock data on init', () => {
    expect(component.stockData.length).toBe(3);
    expect(component.filteredStock.length).toBe(3);
  });

  it('should extract unique categories', () => {
    expect(component.categories.length).toBe(3);
    expect(component.categories).toContain('Electronics');
    expect(component.categories).toContain('Furniture');
    expect(component.categories).toContain('Stationery');
  });

  it('should filter by search term (product name)', () => {
    component.searchTerm = 'Laptop';
    component.filterStock();
    expect(component.filteredStock.length).toBe(1);
    expect(component.filteredStock[0].productName).toBe('Laptop');
  });

  it('should filter by search term (supplier name)', () => {
    component.searchTerm = 'TechWorld';
    component.filterStock();
    expect(component.filteredStock.length).toBe(1);
    expect(component.filteredStock[0].supplierName).toBe('TechWorld');
  });

  it('should filter by category', () => {
    component.selectedCategory = 'Electronics';
    component.filterStock();
    expect(component.filteredStock.length).toBe(1);
    expect(component.filteredStock[0].category).toBe('Electronics');
  });

  it('should filter by status', () => {
    component.selectedStatus = 'Low Stock';
    component.filterStock();
    expect(component.filteredStock.length).toBe(1);
    expect(component.filteredStock[0].status).toBe('Low Stock');
  });

  it('should combine search and category filters', () => {
    component.searchTerm = 'Laptop';
    component.selectedCategory = 'Electronics';
    component.filterStock();
    expect(component.filteredStock.length).toBe(1);
  });

  it('should calculate total value of filtered items', () => {
    expect(component.getTotalValue()).toBe(3282500);
  });

  it('should calculate total quantity of filtered items', () => {
    expect(component.getTotalQuantity()).toBe(175);
  });

  it('should navigate to add stock page', () => {
    component.goToAddStock();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/stock/add']);
  });

  it('should return correct status class', () => {
    expect(component.getStatusClass('In Stock')).toBe('status-in-stock');
    expect(component.getStatusClass('Low Stock')).toBe('status-low-stock');
    expect(component.getStatusClass('Out of Stock')).toBe('status-out-of-stock');
    expect(component.getStatusClass('Reserved')).toBe('status-reserved');
    expect(component.getStatusClass('Unknown')).toBe('');
  });
});

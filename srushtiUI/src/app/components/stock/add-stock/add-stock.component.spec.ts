import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AddStockComponent } from './add-stock.component';
import { StockService } from '../../../services/stock.service';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('AddStockComponent', () => {
  let component: AddStockComponent;
  let fixture: ComponentFixture<AddStockComponent>;
  let stockServiceSpy: jasmine.SpyObj<StockService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    stockServiceSpy = jasmine.createSpyObj('StockService', ['addStockData']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [AddStockComponent, FormsModule],
      providers: [
        { provide: StockService, useValue: stockServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AddStockComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with empty form fields', () => {
    expect(component.stockEntry.productName).toBe('');
    expect(component.stockEntry.category).toBe('');
    expect(component.stockEntry.quantity).toBe(0);
    expect(component.stockEntry.unitPrice).toBe(0);
  });

  it('should have predefined categories', () => {
    expect(component.categories.length).toBeGreaterThan(0);
    expect(component.categories).toContain('Electronics');
    expect(component.categories).toContain('Furniture');
  });

  it('should have predefined locations', () => {
    expect(component.locations.length).toBeGreaterThan(0);
    expect(component.locations).toContain('Warehouse A');
  });

  it('should have predefined statuses', () => {
    expect(component.statuses.length).toBeGreaterThan(0);
    expect(component.statuses).toContain('In Stock');
    expect(component.statuses).toContain('Low Stock');
  });

  it('should calculate total value correctly', () => {
    component.stockEntry.quantity = 10;
    component.stockEntry.unitPrice = 500;
    expect(component.totalValue).toBe(5000);
  });

  it('should show error when required fields are empty', () => {
    component.onSubmit();
    expect(component.errorMessage).toBeTruthy();
    expect(stockServiceSpy.addStockData).not.toHaveBeenCalled();
  });

  it('should submit form with valid data', () => {
    const mockStock = {
      id: 5, productName: 'Keyboard', category: 'Electronics', quantity: 25,
      unitPrice: 1500, totalValue: 37500, supplierName: 'KeyTech',
      location: 'Store Front', stockDate: '2026-03-25', status: 'In Stock', remarks: ''
    };
    stockServiceSpy.addStockData.and.returnValue(of(mockStock));

    component.stockEntry.productName = 'Keyboard';
    component.stockEntry.category = 'Electronics';
    component.stockEntry.quantity = 25;
    component.stockEntry.unitPrice = 1500;
    component.stockEntry.supplierName = 'KeyTech';
    component.stockEntry.location = 'Store Front';
    component.stockEntry.stockDate = '2026-03-25';
    component.stockEntry.status = 'In Stock';
    component.onSubmit();

    expect(stockServiceSpy.addStockData).toHaveBeenCalled();
    expect(component.successMessage).toBeTruthy();
  });

  it('should navigate to stock list', () => {
    component.goToList();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/stock/list']);
  });
});

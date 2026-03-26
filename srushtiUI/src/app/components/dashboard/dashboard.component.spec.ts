import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DashboardComponent } from './dashboard.component';
import { AuthService } from '../../services/auth.service';
import { SalesService } from '../../services/sales.service';
import { PurchaseService } from '../../services/purchase.service';
import { SalesReturnService } from '../../services/sales-return.service';
import { PurchaseReturnService } from '../../services/purchase-return.service';
import { StockService } from '../../services/stock.service';
import { of } from 'rxjs';
import { RouterModule } from '@angular/router';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;

  const mockAuthService = {
    currentUserValue: { fullName: 'Test User', role: 'admin' },
    isLoggedIn: true,
    isAdmin: true,
    currentUser$: of({ id: 1, username: 'admin', password: '', fullName: 'Test User', email: '', role: 'admin' as const })
  };

  const mockSalesService = {
    getSalesData: () => of([
      { id: 1, productName: 'Laptop', category: 'Electronics', quantity: 5, unitPrice: 45000, totalAmount: 225000, customerName: 'Test', salesDate: '2026-03-01', paymentMethod: 'Cash', remarks: '' }
    ])
  };

  const mockPurchaseService = {
    getPurchaseData: () => of([
      { id: 1, productName: 'Material', category: 'Raw', quantity: 10, unitPrice: 500, totalAmount: 5000, supplierName: 'Test', purchaseDate: '2026-03-01', paymentMethod: 'Cash', remarks: '' }
    ])
  };

  const mockSalesReturnService = {
    getReturnData: () => of([
      { id: 1, productName: 'Laptop', category: 'Electronics', quantity: 1, unitPrice: 45000, totalAmount: 45000, customerName: 'Test', returnDate: '2026-03-12', reason: 'Defective', refundMethod: 'Cash', remarks: '' }
    ])
  };

  const mockPurchaseReturnService = {
    getReturnData: () => of([
      { id: 1, productName: 'Material', category: 'Raw', quantity: 5, unitPrice: 500, totalAmount: 2500, supplierName: 'Test', returnDate: '2026-03-10', reason: 'Quality', refundMethod: 'Cash', remarks: '' }
    ])
  };

  const mockStockService = {
    getStockData: () => of([
      { id: 1, productName: 'Laptop', category: 'Electronics', quantity: 50, unitPrice: 45000, totalValue: 2250000, supplierName: 'Test', location: 'Warehouse A', stockDate: '2026-03-01', status: 'In Stock', remarks: '' }
    ])
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent, RouterModule.forRoot([])],
      providers: [
        { provide: AuthService, useValue: mockAuthService },
        { provide: SalesService, useValue: mockSalesService },
        { provide: PurchaseService, useValue: mockPurchaseService },
        { provide: SalesReturnService, useValue: mockSalesReturnService },
        { provide: PurchaseReturnService, useValue: mockPurchaseReturnService },
        { provide: StockService, useValue: mockStockService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load sales data on init', () => {
    expect(component.totalSales).toBe(1);
    expect(component.totalRevenue).toBe(225000);
  });

  it('should load purchase data on init', () => {
    expect(component.totalPurchases).toBe(1);
    expect(component.totalExpenditure).toBe(5000);
  });

  it('should load sales return data on init', () => {
    expect(component.totalSalesReturns).toBe(1);
    expect(component.totalSalesRefund).toBe(45000);
  });

  it('should load purchase return data on init', () => {
    expect(component.totalPurchaseReturns).toBe(1);
    expect(component.totalPurchaseRefund).toBe(2500);
  });

  it('should load stock data on init', () => {
    expect(component.totalStockItems).toBe(1);
    expect(component.totalStockValue).toBe(2250000);
  });

  it('should have recent sales data', () => {
    expect(component.recentSales.length).toBe(1);
    expect(component.recentSales[0].productName).toBe('Laptop');
  });

  it('should have recent purchases data', () => {
    expect(component.recentPurchases.length).toBe(1);
    expect(component.recentPurchases[0].productName).toBe('Material');
  });
});

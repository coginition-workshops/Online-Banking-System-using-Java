import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { StockData } from '../models/stock.model';
import { buildCategoryBreakdown, CategoryBreakdown } from '../utils/report.utils';

export interface LocationBreakdown {
  location: string;
  count: number;
  amount: number;
}

export interface StatusBreakdown {
  status: string;
  count: number;
  amount: number;
}

@Injectable({
  providedIn: 'root'
})
export class StockService {
  private stockData: StockData[] = [
    {
      id: 1,
      productName: 'Laptop',
      category: 'Electronics',
      quantity: 50,
      unitPrice: 45000,
      totalValue: 2250000,
      supplierName: 'TechWorld Pvt Ltd',
      location: 'Warehouse A',
      stockDate: '2026-03-01',
      status: 'In Stock',
      remarks: 'Latest model'
    },
    {
      id: 2,
      productName: 'Office Chair',
      category: 'Furniture',
      quantity: 120,
      unitPrice: 8500,
      totalValue: 1020000,
      supplierName: 'FurniCraft India',
      location: 'Warehouse B',
      stockDate: '2026-03-05',
      status: 'In Stock',
      remarks: 'Ergonomic design'
    },
    {
      id: 3,
      productName: 'Printer Ink',
      category: 'Stationery',
      quantity: 5,
      unitPrice: 2500,
      totalValue: 12500,
      supplierName: 'PrintSupply Co',
      location: 'Warehouse A',
      stockDate: '2026-03-10',
      status: 'Low Stock',
      remarks: 'Reorder needed'
    },
    {
      id: 4,
      productName: 'Monitor',
      category: 'Electronics',
      quantity: 0,
      unitPrice: 18000,
      totalValue: 0,
      supplierName: 'TechWorld Pvt Ltd',
      location: 'Warehouse C',
      stockDate: '2026-02-20',
      status: 'Out of Stock',
      remarks: 'Awaiting shipment'
    }
  ];

  private stockSubject = new BehaviorSubject<StockData[]>(this.stockData);

  getStockData(): Observable<StockData[]> {
    return this.stockSubject.asObservable();
  }

  addStockData(data: Omit<StockData, 'id' | 'totalValue'>): Observable<StockData> {
    const newStock: StockData = {
      ...data,
      id: this.stockData.length > 0 ? Math.max(...this.stockData.map(s => s.id)) + 1 : 1,
      totalValue: data.quantity * data.unitPrice
    };
    this.stockData.push(newStock);
    this.stockSubject.next([...this.stockData]);
    return of(newStock);
  }

  deleteStockData(id: number): Observable<boolean> {
    this.stockData = this.stockData.filter(s => s.id !== id);
    this.stockSubject.next([...this.stockData]);
    return of(true);
  }

  getStockReport(): Observable<{
    totalItems: number;
    totalValue: number;
    totalQuantity: number;
    categoryBreakdown: CategoryBreakdown[];
    locationBreakdown: LocationBreakdown[];
    statusBreakdown: StatusBreakdown[];
  }> {
    const totalItems = this.stockData.length;
    const totalValue = this.stockData.reduce((sum, s) => sum + s.totalValue, 0);
    const totalQuantity = this.stockData.reduce((sum, s) => sum + s.quantity, 0);
    const categoryBreakdown = buildCategoryBreakdown(
      this.stockData.map(s => ({ category: s.category, totalAmount: s.totalValue }))
    );
    const locationBreakdown = this.buildLocationBreakdown();
    const statusBreakdown = this.buildStatusBreakdown();

    return of({ totalItems, totalValue, totalQuantity, categoryBreakdown, locationBreakdown, statusBreakdown });
  }

  private buildLocationBreakdown(): LocationBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.stockData.forEach(item => {
      const existing = map.get(item.location) || { count: 0, amount: 0 };
      map.set(item.location, {
        count: existing.count + 1,
        amount: existing.amount + item.totalValue
      });
    });
    return Array.from(map.entries()).map(([location, data]) => ({ location, ...data }));
  }

  private buildStatusBreakdown(): StatusBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.stockData.forEach(item => {
      const existing = map.get(item.status) || { count: 0, amount: 0 };
      map.set(item.status, {
        count: existing.count + 1,
        amount: existing.amount + item.totalValue
      });
    });
    return Array.from(map.entries()).map(([status, data]) => ({ status, ...data }));
  }
}

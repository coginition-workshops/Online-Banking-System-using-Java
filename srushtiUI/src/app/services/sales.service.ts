import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { SalesData } from '../models/sales.model';

@Injectable({
  providedIn: 'root'
})
export class SalesService {
  private salesData: SalesData[] = [
    {
      id: 1,
      productName: 'Laptop',
      category: 'Electronics',
      quantity: 5,
      unitPrice: 45000,
      totalAmount: 225000,
      customerName: 'Rajesh Kumar',
      salesDate: '2026-03-01',
      paymentMethod: 'Credit Card',
      remarks: 'Bulk order'
    },
    {
      id: 2,
      productName: 'Office Chair',
      category: 'Furniture',
      quantity: 10,
      unitPrice: 8500,
      totalAmount: 85000,
      customerName: 'Priya Sharma',
      salesDate: '2026-03-05',
      paymentMethod: 'Bank Transfer',
      remarks: 'Corporate order'
    },
    {
      id: 3,
      productName: 'Printer',
      category: 'Electronics',
      quantity: 3,
      unitPrice: 15000,
      totalAmount: 45000,
      customerName: 'Amit Patel',
      salesDate: '2026-03-10',
      paymentMethod: 'Cash',
      remarks: ''
    }
  ];

  private salesSubject = new BehaviorSubject<SalesData[]>(this.salesData);

  getSalesData(): Observable<SalesData[]> {
    return this.salesSubject.asObservable();
  }

  addSalesData(data: Omit<SalesData, 'id' | 'totalAmount'>): Observable<SalesData> {
    const newSale: SalesData = {
      ...data,
      id: this.salesData.length > 0 ? Math.max(...this.salesData.map(s => s.id)) + 1 : 1,
      totalAmount: data.quantity * data.unitPrice
    };
    this.salesData.push(newSale);
    this.salesSubject.next([...this.salesData]);
    return of(newSale);
  }

  deleteSalesData(id: number): Observable<boolean> {
    this.salesData = this.salesData.filter(s => s.id !== id);
    this.salesSubject.next([...this.salesData]);
    return of(true);
  }

  getSalesReport(): Observable<{
    totalSales: number;
    totalRevenue: number;
    categoryBreakdown: { category: string; count: number; revenue: number }[];
    paymentMethodBreakdown: { method: string; count: number; revenue: number }[];
  }> {
    const totalSales = this.salesData.length;
    const totalRevenue = this.salesData.reduce((sum, s) => sum + s.totalAmount, 0);

    const categoryMap = new Map<string, { count: number; revenue: number }>();
    this.salesData.forEach(s => {
      const existing = categoryMap.get(s.category) || { count: 0, revenue: 0 };
      categoryMap.set(s.category, {
        count: existing.count + 1,
        revenue: existing.revenue + s.totalAmount
      });
    });

    const paymentMap = new Map<string, { count: number; revenue: number }>();
    this.salesData.forEach(s => {
      const existing = paymentMap.get(s.paymentMethod) || { count: 0, revenue: 0 };
      paymentMap.set(s.paymentMethod, {
        count: existing.count + 1,
        revenue: existing.revenue + s.totalAmount
      });
    });

    return of({
      totalSales,
      totalRevenue,
      categoryBreakdown: Array.from(categoryMap.entries()).map(([category, data]) => ({
        category,
        ...data
      })),
      paymentMethodBreakdown: Array.from(paymentMap.entries()).map(([method, data]) => ({
        method,
        ...data
      }))
    });
  }
}

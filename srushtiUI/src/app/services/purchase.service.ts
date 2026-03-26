import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { PurchaseData } from '../models/purchase.model';

@Injectable({
  providedIn: 'root'
})
export class PurchaseService {
  private purchaseData: PurchaseData[] = [
    {
      id: 1,
      productName: 'Raw Material A',
      category: 'Raw Materials',
      quantity: 100,
      unitPrice: 500,
      totalAmount: 50000,
      supplierName: 'ABC Suppliers',
      purchaseDate: '2026-03-02',
      paymentMethod: 'Bank Transfer',
      remarks: 'Monthly supply'
    },
    {
      id: 2,
      productName: 'Packaging Material',
      category: 'Packaging',
      quantity: 500,
      unitPrice: 50,
      totalAmount: 25000,
      supplierName: 'PackWell Ltd',
      purchaseDate: '2026-03-08',
      paymentMethod: 'Credit Card',
      remarks: ''
    },
    {
      id: 3,
      productName: 'Office Supplies',
      category: 'Stationery',
      quantity: 200,
      unitPrice: 150,
      totalAmount: 30000,
      supplierName: 'StatMart',
      purchaseDate: '2026-03-15',
      paymentMethod: 'Cash',
      remarks: 'Quarterly purchase'
    }
  ];

  private purchaseSubject = new BehaviorSubject<PurchaseData[]>(this.purchaseData);

  getPurchaseData(): Observable<PurchaseData[]> {
    return this.purchaseSubject.asObservable();
  }

  addPurchaseData(data: Omit<PurchaseData, 'id' | 'totalAmount'>): Observable<PurchaseData> {
    const newPurchase: PurchaseData = {
      ...data,
      id: this.purchaseData.length > 0 ? Math.max(...this.purchaseData.map(p => p.id)) + 1 : 1,
      totalAmount: data.quantity * data.unitPrice
    };
    this.purchaseData.push(newPurchase);
    this.purchaseSubject.next([...this.purchaseData]);
    return of(newPurchase);
  }

  deletePurchaseData(id: number): Observable<boolean> {
    this.purchaseData = this.purchaseData.filter(p => p.id !== id);
    this.purchaseSubject.next([...this.purchaseData]);
    return of(true);
  }

  getPurchaseReport(): Observable<{
    totalPurchases: number;
    totalExpenditure: number;
    categoryBreakdown: { category: string; count: number; expenditure: number }[];
    paymentMethodBreakdown: { method: string; count: number; expenditure: number }[];
  }> {
    const totalPurchases = this.purchaseData.length;
    const totalExpenditure = this.purchaseData.reduce((sum, p) => sum + p.totalAmount, 0);

    const categoryMap = new Map<string, { count: number; expenditure: number }>();
    this.purchaseData.forEach(p => {
      const existing = categoryMap.get(p.category) || { count: 0, expenditure: 0 };
      categoryMap.set(p.category, {
        count: existing.count + 1,
        expenditure: existing.expenditure + p.totalAmount
      });
    });

    const paymentMap = new Map<string, { count: number; expenditure: number }>();
    this.purchaseData.forEach(p => {
      const existing = paymentMap.get(p.paymentMethod) || { count: 0, expenditure: 0 };
      paymentMap.set(p.paymentMethod, {
        count: existing.count + 1,
        expenditure: existing.expenditure + p.totalAmount
      });
    });

    return of({
      totalPurchases,
      totalExpenditure,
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

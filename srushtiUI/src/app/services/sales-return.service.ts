import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { SalesReturnData } from '../models/sales-return.model';
import { buildCategoryBreakdown, buildPaymentMethodBreakdown, CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class SalesReturnService {
  private returnData: SalesReturnData[] = [
    {
      id: 1,
      productName: 'Laptop',
      category: 'Electronics',
      quantity: 1,
      unitPrice: 45000,
      totalAmount: 45000,
      customerName: 'Rajesh Kumar',
      returnDate: '2026-03-12',
      reason: 'Defective product',
      refundMethod: 'Credit Card',
      remarks: 'Screen flickering issue'
    },
    {
      id: 2,
      productName: 'Office Chair',
      category: 'Furniture',
      quantity: 2,
      unitPrice: 8500,
      totalAmount: 17000,
      customerName: 'Priya Sharma',
      returnDate: '2026-03-14',
      reason: 'Wrong item delivered',
      refundMethod: 'Bank Transfer',
      remarks: 'Sent wrong color'
    }
  ];

  private returnSubject = new BehaviorSubject<SalesReturnData[]>(this.returnData);

  getReturnData(): Observable<SalesReturnData[]> {
    return this.returnSubject.asObservable();
  }

  addReturnData(data: Omit<SalesReturnData, 'id' | 'totalAmount'>): Observable<SalesReturnData> {
    const newReturn: SalesReturnData = {
      ...data,
      id: this.returnData.length > 0 ? Math.max(...this.returnData.map(r => r.id)) + 1 : 1,
      totalAmount: data.quantity * data.unitPrice
    };
    this.returnData.push(newReturn);
    this.returnSubject.next([...this.returnData]);
    return of(newReturn);
  }

  deleteReturnData(id: number): Observable<boolean> {
    this.returnData = this.returnData.filter(r => r.id !== id);
    this.returnSubject.next([...this.returnData]);
    return of(true);
  }

  getReturnReport(): Observable<{
    totalReturns: number;
    totalRefundAmount: number;
    categoryBreakdown: CategoryBreakdown[];
    refundMethodBreakdown: PaymentMethodBreakdown[];
  }> {
    const totalReturns = this.returnData.length;
    const totalRefundAmount = this.returnData.reduce((sum, r) => sum + r.totalAmount, 0);
    const categoryBreakdown = buildCategoryBreakdown(this.returnData);
    const refundMethodBreakdown = buildPaymentMethodBreakdown(
      this.returnData.map(r => ({ paymentMethod: r.refundMethod, totalAmount: r.totalAmount }))
    );

    return of({ totalReturns, totalRefundAmount, categoryBreakdown, refundMethodBreakdown });
  }
}

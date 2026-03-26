import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { PurchaseReturnData } from '../models/purchase-return.model';
import { buildCategoryBreakdown, buildPaymentMethodBreakdown, CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class PurchaseReturnService {
  private returnData: PurchaseReturnData[] = [
    {
      id: 1,
      productName: 'Raw Material A',
      category: 'Raw Materials',
      quantity: 10,
      unitPrice: 500,
      totalAmount: 5000,
      supplierName: 'ABC Suppliers',
      returnDate: '2026-03-10',
      reason: 'Quality issue',
      refundMethod: 'Bank Transfer',
      remarks: 'Below acceptable standards'
    },
    {
      id: 2,
      productName: 'Office Supplies',
      category: 'Stationery',
      quantity: 50,
      unitPrice: 150,
      totalAmount: 7500,
      supplierName: 'StatMart',
      returnDate: '2026-03-18',
      reason: 'Damaged in transit',
      refundMethod: 'Cash',
      remarks: 'Packaging was torn'
    }
  ];

  private returnSubject = new BehaviorSubject<PurchaseReturnData[]>(this.returnData);

  getReturnData(): Observable<PurchaseReturnData[]> {
    return this.returnSubject.asObservable();
  }

  addReturnData(data: Omit<PurchaseReturnData, 'id' | 'totalAmount'>): Observable<PurchaseReturnData> {
    const newReturn: PurchaseReturnData = {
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

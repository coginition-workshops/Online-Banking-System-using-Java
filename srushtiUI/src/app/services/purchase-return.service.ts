import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PurchaseReturnData } from '../models/purchase-return.model';
import { environment } from '../../environments/environment';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class PurchaseReturnService {
  private apiUrl = `${environment.apiBaseUrl}/purchasereturn`;

  constructor(private http: HttpClient) {}

  getReturnData(): Observable<PurchaseReturnData[]> {
    return this.http.get<PurchaseReturnData[]>(this.apiUrl);
  }

  addReturnData(data: Omit<PurchaseReturnData, 'id' | 'totalAmount'>): Observable<PurchaseReturnData> {
    return this.http.post<PurchaseReturnData>(this.apiUrl, data);
  }

  deleteReturnData(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getReturnReport(): Observable<{
    totalReturns: number;
    totalRefundAmount: number;
    categoryBreakdown: CategoryBreakdown[];
    refundMethodBreakdown: PaymentMethodBreakdown[];
  }> {
    return this.http.get<{
      totalReturns: number;
      totalRefundAmount: number;
      categoryBreakdown: CategoryBreakdown[];
      refundMethodBreakdown: PaymentMethodBreakdown[];
    }>(`${this.apiUrl}/report`);
  }
}

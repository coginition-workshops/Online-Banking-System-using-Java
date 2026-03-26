import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SalesReturnData } from '../models/sales-return.model';
import { environment } from '../../environments/environment';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class SalesReturnService {
  private apiUrl = `${environment.apiBaseUrl}/salesreturn`;

  constructor(private http: HttpClient) {}

  getReturnData(): Observable<SalesReturnData[]> {
    return this.http.get<SalesReturnData[]>(this.apiUrl);
  }

  addReturnData(data: Omit<SalesReturnData, 'id' | 'totalAmount'>): Observable<SalesReturnData> {
    return this.http.post<SalesReturnData>(this.apiUrl, data);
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

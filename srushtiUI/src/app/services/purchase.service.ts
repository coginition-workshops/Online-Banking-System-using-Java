import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PurchaseData } from '../models/purchase.model';
import { environment } from '../../environments/environment';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class PurchaseService {
  private apiUrl = `${environment.apiBaseUrl}/purchase`;

  constructor(private http: HttpClient) {}

  getPurchaseData(): Observable<PurchaseData[]> {
    return this.http.get<PurchaseData[]>(this.apiUrl);
  }

  addPurchaseData(data: Omit<PurchaseData, 'id' | 'totalAmount'>): Observable<PurchaseData> {
    return this.http.post<PurchaseData>(this.apiUrl, data);
  }

  deletePurchaseData(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getPurchaseReport(): Observable<{
    totalPurchases: number;
    totalExpenditure: number;
    categoryBreakdown: CategoryBreakdown[];
    paymentMethodBreakdown: PaymentMethodBreakdown[];
  }> {
    return this.http.get<{
      totalPurchases: number;
      totalExpenditure: number;
      categoryBreakdown: CategoryBreakdown[];
      paymentMethodBreakdown: PaymentMethodBreakdown[];
    }>(`${this.apiUrl}/report`);
  }
}

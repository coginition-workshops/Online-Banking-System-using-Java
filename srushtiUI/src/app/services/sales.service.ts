import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SalesData } from '../models/sales.model';
import { environment } from '../../environments/environment';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

@Injectable({
  providedIn: 'root'
})
export class SalesService {
  private apiUrl = `${environment.apiBaseUrl}/sales`;

  constructor(private http: HttpClient) {}

  getSalesData(): Observable<SalesData[]> {
    return this.http.get<SalesData[]>(this.apiUrl);
  }

  addSalesData(data: Omit<SalesData, 'id' | 'totalAmount'>): Observable<SalesData> {
    return this.http.post<SalesData>(this.apiUrl, data);
  }

  deleteSalesData(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getSalesReport(): Observable<{
    totalSales: number;
    totalRevenue: number;
    categoryBreakdown: CategoryBreakdown[];
    paymentMethodBreakdown: PaymentMethodBreakdown[];
  }> {
    return this.http.get<{
      totalSales: number;
      totalRevenue: number;
      categoryBreakdown: CategoryBreakdown[];
      paymentMethodBreakdown: PaymentMethodBreakdown[];
    }>(`${this.apiUrl}/report`);
  }
}

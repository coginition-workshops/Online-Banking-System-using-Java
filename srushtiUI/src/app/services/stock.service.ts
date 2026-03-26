import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StockData } from '../models/stock.model';
import { environment } from '../../environments/environment';
import { CategoryBreakdown } from '../utils/report.utils';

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
  private apiUrl = `${environment.apiBaseUrl}/stock`;

  constructor(private http: HttpClient) {}

  getStockData(): Observable<StockData[]> {
    return this.http.get<StockData[]>(this.apiUrl);
  }

  addStockData(data: Omit<StockData, 'id' | 'totalValue'>): Observable<StockData> {
    return this.http.post<StockData>(this.apiUrl, data);
  }

  deleteStockData(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getStockReport(): Observable<{
    totalItems: number;
    totalValue: number;
    totalQuantity: number;
    categoryBreakdown: CategoryBreakdown[];
    locationBreakdown: LocationBreakdown[];
    statusBreakdown: StatusBreakdown[];
  }> {
    return this.http.get<{
      totalItems: number;
      totalValue: number;
      totalQuantity: number;
      categoryBreakdown: CategoryBreakdown[];
      locationBreakdown: LocationBreakdown[];
      statusBreakdown: StatusBreakdown[];
    }>(`${this.apiUrl}/report`);
  }
}

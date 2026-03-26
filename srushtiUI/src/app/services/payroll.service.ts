import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PayrollData } from '../models/payroll.model';
import { environment } from '../../environments/environment';
import { PaymentMethodBreakdown } from '../utils/report.utils';

export interface DepartmentPayrollBreakdown {
  department: string;
  count: number;
  amount: number;
}

export interface MonthlyBreakdown {
  month: string;
  count: number;
  amount: number;
}

@Injectable({
  providedIn: 'root'
})
export class PayrollService {
  private apiUrl = `${environment.apiBaseUrl}/payroll`;

  constructor(private http: HttpClient) {}

  getPayrollData(): Observable<PayrollData[]> {
    return this.http.get<PayrollData[]>(this.apiUrl);
  }

  addPayroll(data: Omit<PayrollData, 'id' | 'grossSalary' | 'totalDeductions' | 'netSalary'>): Observable<PayrollData> {
    return this.http.post<PayrollData>(this.apiUrl, data);
  }

  deletePayroll(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getPayrollReport(): Observable<{
    totalPayrolls: number;
    totalGrossSalary: number;
    totalDeductions: number;
    totalNetSalary: number;
    departmentBreakdown: DepartmentPayrollBreakdown[];
    monthlyBreakdown: MonthlyBreakdown[];
    paymentMethodBreakdown: PaymentMethodBreakdown[];
  }> {
    return this.http.get<{
      totalPayrolls: number;
      totalGrossSalary: number;
      totalDeductions: number;
      totalNetSalary: number;
      departmentBreakdown: DepartmentPayrollBreakdown[];
      monthlyBreakdown: MonthlyBreakdown[];
      paymentMethodBreakdown: PaymentMethodBreakdown[];
    }>(`${this.apiUrl}/report`);
  }
}

import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { PayrollData } from '../models/payroll.model';
import { buildCategoryBreakdown, CategoryBreakdown, buildPaymentMethodBreakdown, PaymentMethodBreakdown } from '../utils/report.utils';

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
  private payrollData: PayrollData[] = [
    {
      id: 1,
      employeeName: 'Rahul Sharma',
      employeeId: 'EMP001',
      department: 'Engineering',
      month: 'March',
      year: 2026,
      basicSalary: 50000,
      hra: 20000,
      da: 10000,
      otherAllowances: 5000,
      grossSalary: 85000,
      pf: 6000,
      tax: 8500,
      otherDeductions: 1000,
      totalDeductions: 15500,
      netSalary: 69500,
      paymentDate: '2026-03-25',
      paymentMethod: 'Bank Transfer',
      status: 'Paid',
      remarks: ''
    },
    {
      id: 2,
      employeeName: 'Priya Patel',
      employeeId: 'EMP002',
      department: 'HR',
      month: 'March',
      year: 2026,
      basicSalary: 42000,
      hra: 16800,
      da: 8400,
      otherAllowances: 4800,
      grossSalary: 72000,
      pf: 5040,
      tax: 7200,
      otherDeductions: 500,
      totalDeductions: 12740,
      netSalary: 59260,
      paymentDate: '2026-03-25',
      paymentMethod: 'Bank Transfer',
      status: 'Paid',
      remarks: ''
    },
    {
      id: 3,
      employeeName: 'Amit Kumar',
      employeeId: 'EMP003',
      department: 'Finance',
      month: 'March',
      year: 2026,
      basicSalary: 32000,
      hra: 12800,
      da: 6400,
      otherAllowances: 3800,
      grossSalary: 55000,
      pf: 3840,
      tax: 5500,
      otherDeductions: 0,
      totalDeductions: 9340,
      netSalary: 45660,
      paymentDate: '2026-03-25',
      paymentMethod: 'Bank Transfer',
      status: 'Paid',
      remarks: ''
    },
    {
      id: 4,
      employeeName: 'Vikram Singh',
      employeeId: 'EMP005',
      department: 'Engineering',
      month: 'February',
      year: 2026,
      basicSalary: 26000,
      hra: 10400,
      da: 5200,
      otherAllowances: 3400,
      grossSalary: 45000,
      pf: 3120,
      tax: 4500,
      otherDeductions: 0,
      totalDeductions: 7620,
      netSalary: 37380,
      paymentDate: '2026-02-25',
      paymentMethod: 'Bank Transfer',
      status: 'Paid',
      remarks: ''
    }
  ];

  private payrollSubject = new BehaviorSubject<PayrollData[]>(this.payrollData);

  getPayrollData(): Observable<PayrollData[]> {
    return this.payrollSubject.asObservable();
  }

  addPayroll(data: Omit<PayrollData, 'id' | 'grossSalary' | 'totalDeductions' | 'netSalary'>): Observable<PayrollData> {
    const grossSalary = data.basicSalary + data.hra + data.da + data.otherAllowances;
    const totalDeductions = data.pf + data.tax + data.otherDeductions;
    const netSalary = grossSalary - totalDeductions;
    const newPayroll: PayrollData = {
      ...data,
      id: this.payrollData.length > 0 ? Math.max(...this.payrollData.map(p => p.id)) + 1 : 1,
      grossSalary,
      totalDeductions,
      netSalary
    };
    this.payrollData.push(newPayroll);
    this.payrollSubject.next([...this.payrollData]);
    return of(newPayroll);
  }

  deletePayroll(id: number): Observable<boolean> {
    this.payrollData = this.payrollData.filter(p => p.id !== id);
    this.payrollSubject.next([...this.payrollData]);
    return of(true);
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
    const totalPayrolls = this.payrollData.length;
    const totalGrossSalary = this.payrollData.reduce((sum, p) => sum + p.grossSalary, 0);
    const totalDeductions = this.payrollData.reduce((sum, p) => sum + p.totalDeductions, 0);
    const totalNetSalary = this.payrollData.reduce((sum, p) => sum + p.netSalary, 0);
    const departmentBreakdown = this.buildDepartmentBreakdown();
    const monthlyBreakdown = this.buildMonthlyBreakdown();
    const paymentMethodBreakdown = buildPaymentMethodBreakdown(
      this.payrollData.map(p => ({ paymentMethod: p.paymentMethod, totalAmount: p.netSalary }))
    );

    return of({ totalPayrolls, totalGrossSalary, totalDeductions, totalNetSalary, departmentBreakdown, monthlyBreakdown, paymentMethodBreakdown });
  }

  private buildDepartmentBreakdown(): DepartmentPayrollBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.payrollData.forEach(item => {
      const existing = map.get(item.department) || { count: 0, amount: 0 };
      map.set(item.department, {
        count: existing.count + 1,
        amount: existing.amount + item.netSalary
      });
    });
    return Array.from(map.entries()).map(([department, data]) => ({ department, ...data }));
  }

  private buildMonthlyBreakdown(): MonthlyBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.payrollData.forEach(item => {
      const key = `${item.month} ${item.year}`;
      const existing = map.get(key) || { count: 0, amount: 0 };
      map.set(key, {
        count: existing.count + 1,
        amount: existing.amount + item.netSalary
      });
    });
    return Array.from(map.entries()).map(([month, data]) => ({ month, ...data }));
  }
}

import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { EmployeeData } from '../models/employee.model';
import { buildCategoryBreakdown, CategoryBreakdown } from '../utils/report.utils';

export interface DepartmentBreakdown {
  department: string;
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
export class EmployeeService {
  private employeeData: EmployeeData[] = [
    {
      id: 1,
      employeeName: 'Rahul Sharma',
      employeeId: 'EMP001',
      department: 'Engineering',
      designation: 'Senior Developer',
      email: 'rahul.sharma@company.com',
      phone: '9876543210',
      joiningDate: '2024-01-15',
      salary: 85000,
      status: 'Active',
      remarks: 'Team lead'
    },
    {
      id: 2,
      employeeName: 'Priya Patel',
      employeeId: 'EMP002',
      department: 'HR',
      designation: 'HR Manager',
      email: 'priya.patel@company.com',
      phone: '9876543211',
      joiningDate: '2023-06-10',
      salary: 72000,
      status: 'Active',
      remarks: ''
    },
    {
      id: 3,
      employeeName: 'Amit Kumar',
      employeeId: 'EMP003',
      department: 'Finance',
      designation: 'Accountant',
      email: 'amit.kumar@company.com',
      phone: '9876543212',
      joiningDate: '2024-03-20',
      salary: 55000,
      status: 'Active',
      remarks: 'Probation period'
    },
    {
      id: 4,
      employeeName: 'Sneha Gupta',
      employeeId: 'EMP004',
      department: 'Marketing',
      designation: 'Marketing Executive',
      email: 'sneha.gupta@company.com',
      phone: '9876543213',
      joiningDate: '2022-11-01',
      salary: 48000,
      status: 'On Leave',
      remarks: 'Maternity leave'
    },
    {
      id: 5,
      employeeName: 'Vikram Singh',
      employeeId: 'EMP005',
      department: 'Engineering',
      designation: 'Junior Developer',
      email: 'vikram.singh@company.com',
      phone: '9876543214',
      joiningDate: '2025-01-10',
      salary: 45000,
      status: 'Active',
      remarks: ''
    }
  ];

  private employeeSubject = new BehaviorSubject<EmployeeData[]>(this.employeeData);

  getEmployeeData(): Observable<EmployeeData[]> {
    return this.employeeSubject.asObservable();
  }

  addEmployee(data: Omit<EmployeeData, 'id'>): Observable<EmployeeData> {
    const newEmployee: EmployeeData = {
      ...data,
      id: this.employeeData.length > 0 ? Math.max(...this.employeeData.map(e => e.id)) + 1 : 1
    };
    this.employeeData.push(newEmployee);
    this.employeeSubject.next([...this.employeeData]);
    return of(newEmployee);
  }

  deleteEmployee(id: number): Observable<boolean> {
    this.employeeData = this.employeeData.filter(e => e.id !== id);
    this.employeeSubject.next([...this.employeeData]);
    return of(true);
  }

  getEmployeeReport(): Observable<{
    totalEmployees: number;
    totalSalary: number;
    activeCount: number;
    departmentBreakdown: DepartmentBreakdown[];
    statusBreakdown: StatusBreakdown[];
  }> {
    const totalEmployees = this.employeeData.length;
    const totalSalary = this.employeeData.reduce((sum, e) => sum + e.salary, 0);
    const activeCount = this.employeeData.filter(e => e.status === 'Active').length;
    const departmentBreakdown = this.buildDepartmentBreakdown();
    const statusBreakdown = this.buildStatusBreakdown();

    return of({ totalEmployees, totalSalary, activeCount, departmentBreakdown, statusBreakdown });
  }

  getEmployeeNames(): string[] {
    return this.employeeData
      .filter(e => e.status === 'Active')
      .map(e => e.employeeName);
  }

  getEmployeeByName(name: string): EmployeeData | undefined {
    return this.employeeData.find(e => e.employeeName === name);
  }

  private buildDepartmentBreakdown(): DepartmentBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.employeeData.forEach(item => {
      const existing = map.get(item.department) || { count: 0, amount: 0 };
      map.set(item.department, {
        count: existing.count + 1,
        amount: existing.amount + item.salary
      });
    });
    return Array.from(map.entries()).map(([department, data]) => ({ department, ...data }));
  }

  private buildStatusBreakdown(): StatusBreakdown[] {
    const map = new Map<string, { count: number; amount: number }>();
    this.employeeData.forEach(item => {
      const existing = map.get(item.status) || { count: 0, amount: 0 };
      map.set(item.status, {
        count: existing.count + 1,
        amount: existing.amount + item.salary
      });
    });
    return Array.from(map.entries()).map(([status, data]) => ({ status, ...data }));
  }
}

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EmployeeData } from '../models/employee.model';
import { environment } from '../../environments/environment';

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
  private apiUrl = `${environment.apiBaseUrl}/employee`;

  constructor(private http: HttpClient) {}

  getEmployeeData(): Observable<EmployeeData[]> {
    return this.http.get<EmployeeData[]>(this.apiUrl);
  }

  addEmployee(data: Omit<EmployeeData, 'id'>): Observable<EmployeeData> {
    return this.http.post<EmployeeData>(this.apiUrl, data);
  }

  deleteEmployee(id: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.apiUrl}/${id}`);
  }

  getEmployeeReport(): Observable<{
    totalEmployees: number;
    totalSalary: number;
    activeCount: number;
    departmentBreakdown: DepartmentBreakdown[];
    statusBreakdown: StatusBreakdown[];
  }> {
    return this.http.get<{
      totalEmployees: number;
      totalSalary: number;
      activeCount: number;
      departmentBreakdown: DepartmentBreakdown[];
      statusBreakdown: StatusBreakdown[];
    }>(`${this.apiUrl}/report`);
  }

  getEmployeeNames(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}/names`);
  }

  getEmployeeByName(name: string): Observable<EmployeeData | undefined> {
    return this.http.get<EmployeeData | undefined>(`${this.apiUrl}/by-name/${encodeURIComponent(name)}`);
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EmployeeService, DepartmentBreakdown, StatusBreakdown } from '../../../services/employee.service';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-employee-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './employee-report.component.html',
  styleUrl: './employee-report.component.scss'
})
export class EmployeeReportComponent implements OnInit {
  totalEmployees = 0;
  totalSalary = 0;
  activeCount = 0;
  departmentBreakdown: DepartmentBreakdown[] = [];
  statusBreakdown: StatusBreakdown[] = [];

  constructor(private employeeService: EmployeeService) {}

  ngOnInit(): void {
    this.employeeService.getEmployeeReport().subscribe(report => {
      this.totalEmployees = report.totalEmployees;
      this.totalSalary = report.totalSalary;
      this.activeCount = report.activeCount;
      this.departmentBreakdown = report.departmentBreakdown;
      this.statusBreakdown = report.statusBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Employee Report',
      totalLabel: 'Total Employees',
      totalCount: this.totalEmployees,
      amountLabel: 'Total Salary Expense',
      totalAmount: this.totalSalary,
      categoryBreakdown: this.departmentBreakdown.map(d => ({
        category: d.department,
        count: d.count,
        amount: d.amount
      })),
      methodBreakdown: this.statusBreakdown.map(s => ({
        method: s.status,
        count: s.count,
        amount: s.amount
      })),
      methodColumnHeader: 'Status',
      amountColumnHeader: 'Salary'
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'Active': return 'status-active';
      case 'On Leave': return 'status-on-leave';
      case 'Resigned': return 'status-resigned';
      case 'Terminated': return 'status-terminated';
      default: return '';
    }
  }
}

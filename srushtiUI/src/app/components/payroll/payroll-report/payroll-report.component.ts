import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PayrollService, DepartmentPayrollBreakdown, MonthlyBreakdown } from '../../../services/payroll.service';
import { PaymentMethodBreakdown } from '../../../utils/report.utils';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-payroll-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payroll-report.component.html',
  styleUrl: './payroll-report.component.scss'
})
export class PayrollReportComponent implements OnInit {
  totalPayrolls = 0;
  totalGrossSalary = 0;
  totalDeductions = 0;
  totalNetSalary = 0;
  departmentBreakdown: DepartmentPayrollBreakdown[] = [];
  monthlyBreakdown: MonthlyBreakdown[] = [];
  paymentMethodBreakdown: PaymentMethodBreakdown[] = [];

  constructor(private payrollService: PayrollService) {}

  ngOnInit(): void {
    this.payrollService.getPayrollReport().subscribe(report => {
      this.totalPayrolls = report.totalPayrolls;
      this.totalGrossSalary = report.totalGrossSalary;
      this.totalDeductions = report.totalDeductions;
      this.totalNetSalary = report.totalNetSalary;
      this.departmentBreakdown = report.departmentBreakdown;
      this.monthlyBreakdown = report.monthlyBreakdown;
      this.paymentMethodBreakdown = report.paymentMethodBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Payroll Report',
      totalLabel: 'Total Payroll Entries',
      totalCount: this.totalPayrolls,
      amountLabel: 'Total Net Salary',
      totalAmount: this.totalNetSalary,
      categoryBreakdown: this.departmentBreakdown.map(d => ({
        category: d.department,
        count: d.count,
        amount: d.amount
      })),
      methodBreakdown: this.paymentMethodBreakdown,
      methodColumnHeader: 'Payment Method',
      amountColumnHeader: 'Net Salary'
    });
  }
}

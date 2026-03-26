import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PayrollService } from '../../../services/payroll.service';
import { PayrollData } from '../../../models/payroll.model';

@Component({
  selector: 'app-payroll-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payroll-list.component.html',
  styleUrl: './payroll-list.component.scss'
})
export class PayrollListComponent implements OnInit {
  payrollData: PayrollData[] = [];
  filteredPayroll: PayrollData[] = [];
  searchTerm = '';
  selectedDepartment = '';
  selectedMonth = '';
  selectedStatus = '';
  departments: string[] = [];
  months: string[] = [];
  statuses: string[] = [];

  constructor(
    private payrollService: PayrollService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.payrollService.getPayrollData().subscribe(data => {
      this.payrollData = data;
      this.filteredPayroll = data;
      this.departments = [...new Set(data.map(p => p.department))];
      this.months = [...new Set(data.map(p => `${p.month} ${p.year}`))];
      this.statuses = [...new Set(data.map(p => p.status))];
      this.filterPayroll();
    });
  }

  filterPayroll(): void {
    this.filteredPayroll = this.payrollData.filter(payroll => {
      const matchesSearch = !this.searchTerm ||
        payroll.employeeName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        payroll.employeeId.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesDepartment = !this.selectedDepartment || payroll.department === this.selectedDepartment;
      const matchesMonth = !this.selectedMonth || `${payroll.month} ${payroll.year}` === this.selectedMonth;
      const matchesStatus = !this.selectedStatus || payroll.status === this.selectedStatus;
      return matchesSearch && matchesDepartment && matchesMonth && matchesStatus;
    });
  }

  deletePayroll(id: number): void {
    if (confirm('Are you sure you want to delete this payroll entry?')) {
      this.payrollService.deletePayroll(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddPayroll(): void {
    this.router.navigate(['/payroll/add']);
  }

  getTotalGross(): number {
    return this.filteredPayroll.reduce((sum, p) => sum + p.grossSalary, 0);
  }

  getTotalNet(): number {
    return this.filteredPayroll.reduce((sum, p) => sum + p.netSalary, 0);
  }

  getTotalDeductions(): number {
    return this.filteredPayroll.reduce((sum, p) => sum + p.totalDeductions, 0);
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'Paid': return 'status-paid';
      case 'Pending': return 'status-pending';
      case 'On Hold': return 'status-on-hold';
      case 'Cancelled': return 'status-cancelled';
      default: return '';
    }
  }
}

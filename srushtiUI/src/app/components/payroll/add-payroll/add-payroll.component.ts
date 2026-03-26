import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PayrollService } from '../../../services/payroll.service';
import { EmployeeService } from '../../../services/employee.service';

@Component({
  selector: 'app-add-payroll',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-payroll.component.html',
  styleUrl: './add-payroll.component.scss'
})
export class AddPayrollComponent implements OnInit {
  successMessage = '';
  errorMessage = '';

  payrollEntry = {
    employeeName: '',
    employeeId: '',
    department: '',
    month: '',
    year: 2026,
    basicSalary: 0,
    hra: 0,
    da: 0,
    otherAllowances: 0,
    pf: 0,
    tax: 0,
    otherDeductions: 0,
    paymentDate: '',
    paymentMethod: '',
    status: '',
    remarks: ''
  };

  employeeNames: string[] = [];
  months = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
  years = [2024, 2025, 2026, 2027];
  paymentMethods = ['Bank Transfer', 'Cheque', 'Cash', 'UPI'];
  statuses = ['Paid', 'Pending', 'On Hold', 'Cancelled'];

  constructor(
    private payrollService: PayrollService,
    private employeeService: EmployeeService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.employeeService.getEmployeeNames().subscribe(names => {
      this.employeeNames = names;
    });
  }

  onEmployeeSelect(): void {
    this.employeeService.getEmployeeByName(this.payrollEntry.employeeName).subscribe(emp => {
      if (emp) {
        this.payrollEntry.employeeId = emp.employeeId;
        this.payrollEntry.department = emp.department;
        this.payrollEntry.basicSalary = Math.round(emp.salary * 0.58);
        this.payrollEntry.hra = Math.round(emp.salary * 0.24);
        this.payrollEntry.da = Math.round(emp.salary * 0.12);
        this.payrollEntry.otherAllowances = emp.salary - this.payrollEntry.basicSalary - this.payrollEntry.hra - this.payrollEntry.da;
        this.payrollEntry.pf = Math.round(this.payrollEntry.basicSalary * 0.12);
        this.payrollEntry.tax = Math.round(emp.salary * 0.1);
      }
    });
  }

  get grossSalary(): number {
    return this.payrollEntry.basicSalary + this.payrollEntry.hra + this.payrollEntry.da + this.payrollEntry.otherAllowances;
  }

  get totalDeductions(): number {
    return this.payrollEntry.pf + this.payrollEntry.tax + this.payrollEntry.otherDeductions;
  }

  get netSalary(): number {
    return this.grossSalary - this.totalDeductions;
  }

  onSubmit(): void {
    if (!this.payrollEntry.employeeName || !this.payrollEntry.employeeId || !this.payrollEntry.department ||
        !this.payrollEntry.month || !this.payrollEntry.year || !this.payrollEntry.basicSalary ||
        !this.payrollEntry.paymentDate || !this.payrollEntry.paymentMethod || !this.payrollEntry.status) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.payrollService.addPayroll(this.payrollEntry).subscribe({
      next: () => {
        this.successMessage = 'Payroll entry added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add payroll entry. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/payroll/list']);
  }

  private resetForm(): void {
    this.payrollEntry = {
      employeeName: '',
      employeeId: '',
      department: '',
      month: '',
      year: 2026,
      basicSalary: 0,
      hra: 0,
      da: 0,
      otherAllowances: 0,
      pf: 0,
      tax: 0,
      otherDeductions: 0,
      paymentDate: '',
      paymentMethod: '',
      status: '',
      remarks: ''
    };
  }
}

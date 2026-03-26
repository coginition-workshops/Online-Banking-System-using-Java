import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { EmployeeService } from '../../../services/employee.service';

@Component({
  selector: 'app-add-employee',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-employee.component.html',
  styleUrl: './add-employee.component.scss'
})
export class AddEmployeeComponent {
  successMessage = '';
  errorMessage = '';

  employeeEntry = {
    employeeName: '',
    employeeId: '',
    department: '',
    designation: '',
    email: '',
    phone: '',
    joiningDate: '',
    salary: 0,
    status: '',
    remarks: ''
  };

  departments = ['Engineering', 'HR', 'Finance', 'Marketing', 'Operations', 'Sales', 'Other'];
  statuses = ['Active', 'On Leave', 'Resigned', 'Terminated'];

  constructor(
    private employeeService: EmployeeService,
    private router: Router
  ) {}

  onSubmit(): void {
    if (!this.employeeEntry.employeeName || !this.employeeEntry.employeeId || !this.employeeEntry.department ||
        !this.employeeEntry.designation || !this.employeeEntry.email || !this.employeeEntry.phone ||
        !this.employeeEntry.joiningDate || !this.employeeEntry.salary || !this.employeeEntry.status) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.employeeService.addEmployee(this.employeeEntry).subscribe({
      next: () => {
        this.successMessage = 'Employee added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add employee. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/employee/list']);
  }

  private resetForm(): void {
    this.employeeEntry = {
      employeeName: '',
      employeeId: '',
      department: '',
      designation: '',
      email: '',
      phone: '',
      joiningDate: '',
      salary: 0,
      status: '',
      remarks: ''
    };
  }
}

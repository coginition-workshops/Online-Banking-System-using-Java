import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { EmployeeService } from '../../../services/employee.service';
import { EmployeeData } from '../../../models/employee.model';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.scss'
})
export class EmployeeListComponent implements OnInit {
  employeeData: EmployeeData[] = [];
  filteredEmployees: EmployeeData[] = [];
  searchTerm = '';
  selectedDepartment = '';
  selectedStatus = '';
  departments: string[] = [];
  statuses: string[] = [];

  constructor(
    private employeeService: EmployeeService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.employeeService.getEmployeeData().subscribe(data => {
      this.employeeData = data;
      this.filteredEmployees = data;
      this.departments = [...new Set(data.map(e => e.department))];
      this.statuses = [...new Set(data.map(e => e.status))];
      this.filterEmployees();
    });
  }

  filterEmployees(): void {
    this.filteredEmployees = this.employeeData.filter(emp => {
      const matchesSearch = !this.searchTerm ||
        emp.employeeName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        emp.employeeId.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        emp.designation.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesDepartment = !this.selectedDepartment || emp.department === this.selectedDepartment;
      const matchesStatus = !this.selectedStatus || emp.status === this.selectedStatus;
      return matchesSearch && matchesDepartment && matchesStatus;
    });
  }

  deleteEmployee(id: number): void {
    if (confirm('Are you sure you want to delete this employee?')) {
      this.employeeService.deleteEmployee(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddEmployee(): void {
    this.router.navigate(['/employee/add']);
  }

  getTotalSalary(): number {
    return this.filteredEmployees.reduce((sum, e) => sum + e.salary, 0);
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

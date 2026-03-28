import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-employee-salary',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h4><i class="bi bi-people me-2"></i>Employee Salary</h4>
      <button class="btn btn-primary" (click)="showForm = !showForm">
        <i class="bi bi-plus-lg me-1"></i> {{ showForm ? 'Cancel' : 'Add Salary' }}
      </button>
    </div>

    <div *ngIf="showForm" class="card mb-4">
      <div class="card-header bg-primary text-white">Add Salary Entry</div>
      <div class="card-body">
        <div class="row mb-3">
          <div class="col-md-3">
            <label class="form-label">Employee</label>
            <select class="form-select" [(ngModel)]="newSalary.employeeId">
              <option value="">Select Employee</option>
              <option *ngFor="let e of employees" [value]="e.id">{{ e.name }} - {{ e.designation }}</option>
            </select>
          </div>
          <div class="col-md-2">
            <label class="form-label">Month</label>
            <select class="form-select" [(ngModel)]="newSalary.month">
              <option [value]="0">Select</option>
              <option *ngFor="let m of [1,2,3,4,5,6,7,8,9,10,11,12]" [value]="m">{{ m }}</option>
            </select>
          </div>
          <div class="col-md-1">
            <label class="form-label">Year</label>
            <input type="number" class="form-control" [(ngModel)]="newSalary.year">
          </div>
          <div class="col-md-2">
            <label class="form-label">Basic Salary</label>
            <input type="number" class="form-control" [(ngModel)]="newSalary.basicSalary" (change)="calcNet()">
          </div>
          <div class="col-md-2">
            <label class="form-label">Allowances</label>
            <input type="number" class="form-control" [(ngModel)]="newSalary.allowances" (change)="calcNet()">
          </div>
          <div class="col-md-2">
            <label class="form-label">Deductions</label>
            <input type="number" class="form-control" [(ngModel)]="newSalary.deductions" (change)="calcNet()">
          </div>
        </div>
        <div class="d-flex justify-content-between align-items-center">
          <h5>Net Salary: {{ netSalary | currency:'INR' }}</h5>
          <button class="btn btn-success" (click)="submitSalary()" [disabled]="saving">Save</button>
        </div>
      </div>
    </div>

    <ul class="nav nav-tabs mb-3">
      <li class="nav-item">
        <a class="nav-link" [class.active]="tab === 'all'" (click)="tab = 'all'" role="button">All Salaries</a>
      </li>
      <li class="nav-item">
        <a class="nav-link" [class.active]="tab === 'pending'" (click)="tab = 'pending'; loadPending()" role="button">
          Pending <span class="badge bg-warning text-dark ms-1" *ngIf="pendingSalaries.length">{{ pendingSalaries.length }}</span>
        </a>
      </li>
    </ul>

    <div *ngIf="tab === 'all'" class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Employee</th><th>Month</th><th>Basic</th><th>Allowances</th><th>Deductions</th><th>Net</th><th>Status</th><th>Action</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let s of salaries">
              <td>{{ s.employeeName }}</td>
              <td>{{ s.month }}</td>
              <td>{{ s.basicSalary | currency:'INR' }}</td>
              <td>{{ s.allowances | currency:'INR' }}</td>
              <td>{{ s.deductions | currency:'INR' }}</td>
              <td class="fw-bold">{{ s.netSalary | currency:'INR' }}</td>
              <td>
                <span class="badge" [class.bg-success]="s.status === 'Paid'" [class.bg-warning]="s.status === 'Pending'">{{ s.status }}</span>
              </td>
              <td>
                <button *ngIf="s.status === 'Pending'" class="btn btn-sm btn-success" (click)="processSalary(s.id)">
                  <i class="bi bi-check-lg"></i> Pay
                </button>
              </td>
            </tr>
            <tr *ngIf="!salaries.length"><td colspan="8" class="text-center text-muted py-3">No salary records</td></tr>
          </tbody>
        </table>
      </div>
    </div>

    <div *ngIf="tab === 'pending'" class="card">
      <div class="card-header bg-warning text-dark"><i class="bi bi-clock me-2"></i>Pending Salaries</div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Employee</th><th>Month</th><th>Net Salary</th><th>Action</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let s of pendingSalaries">
              <td>{{ s.employeeName }}</td>
              <td>{{ s.month }}</td>
              <td class="fw-bold">{{ s.netSalary | currency:'INR' }}</td>
              <td>
                <button class="btn btn-sm btn-success" (click)="processSalary(s.id)"><i class="bi bi-check-lg"></i> Process</button>
              </td>
            </tr>
            <tr *ngIf="!pendingSalaries.length"><td colspan="4" class="text-center text-muted py-3">No pending salaries</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class EmployeeSalaryComponent implements OnInit {
  salaries: any[] = [];
  pendingSalaries: any[] = [];
  employees: any[] = [];
  showForm = false;
  saving = false;
  tab = 'all';
  netSalary = 0;
  newSalary: any = { employeeId: '', month: new Date().getMonth() + 1, year: new Date().getFullYear(), basicSalary: 0, allowances: 0, deductions: 0 };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadSalaries();
    this.api.getEmployees().subscribe(r => { if (r.success) this.employees = r.data; });
  }

  loadSalaries(): void { this.api.getSalaries().subscribe(r => { if (r.success) this.salaries = r.data; }); }
  loadPending(): void { this.api.getPendingSalaries().subscribe(r => { if (r.success) this.pendingSalaries = r.data; }); }

  calcNet(): void {
    this.netSalary = (this.newSalary.basicSalary || 0) + (this.newSalary.allowances || 0) - (this.newSalary.deductions || 0);
  }

  submitSalary(): void {
    this.saving = true;
    const payload = { employeeId: Number(this.newSalary.employeeId), month: Number(this.newSalary.month), year: Number(this.newSalary.year), allowances: Number(this.newSalary.allowances), deductions: Number(this.newSalary.deductions), basicSalary: Number(this.newSalary.basicSalary) };
    this.api.createSalary(payload).subscribe({
      next: (r) => { this.saving = false; if (r.success) { this.showForm = false; this.loadSalaries(); this.newSalary = { employeeId: '', month: new Date().getMonth() + 1, year: new Date().getFullYear(), basicSalary: 0, allowances: 0, deductions: 0 }; } },
      error: () => this.saving = false
    });
  }

  processSalary(id: number): void {
    this.api.processSalary(id).subscribe({
      next: (r) => { if (r.success) { this.loadSalaries(); this.loadPending(); } }
    });
  }
}

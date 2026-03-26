import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PayrollListComponent } from './payroll-list.component';
import { PayrollService } from '../../../services/payroll.service';

describe('PayrollListComponent', () => {
  let component: PayrollListComponent;
  let fixture: ComponentFixture<PayrollListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PayrollListComponent],
      providers: [provideRouter([]), PayrollService]
    }).compileComponents();

    fixture = TestBed.createComponent(PayrollListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load payroll data on init', () => {
    expect(component.payrollData.length).toBeGreaterThan(0);
  });

  it('should filter payroll by search term', () => {
    component.searchTerm = 'Rahul';
    component.filterPayroll();
    expect(component.filteredPayroll.length).toBeGreaterThan(0);
    expect(component.filteredPayroll[0].employeeName).toContain('Rahul');
  });

  it('should filter payroll by department', () => {
    component.selectedDepartment = 'Engineering';
    component.filterPayroll();
    component.filteredPayroll.forEach(p => {
      expect(p.department).toBe('Engineering');
    });
  });

  it('should filter payroll by month', () => {
    component.selectedMonth = 'March 2026';
    component.filterPayroll();
    component.filteredPayroll.forEach(p => {
      expect(p.month).toBe('March');
    });
  });

  it('should filter payroll by status', () => {
    component.selectedStatus = 'Paid';
    component.filterPayroll();
    component.filteredPayroll.forEach(p => {
      expect(p.status).toBe('Paid');
    });
  });

  it('should calculate total gross salary', () => {
    const total = component.getTotalGross();
    expect(total).toBeGreaterThan(0);
  });

  it('should calculate total net salary', () => {
    const total = component.getTotalNet();
    expect(total).toBeGreaterThan(0);
  });

  it('should calculate total deductions', () => {
    const total = component.getTotalDeductions();
    expect(total).toBeGreaterThan(0);
  });

  it('should return status class', () => {
    expect(component.getStatusClass('Paid')).toBe('status-paid');
    expect(component.getStatusClass('Pending')).toBe('status-pending');
    expect(component.getStatusClass('On Hold')).toBe('status-on-hold');
    expect(component.getStatusClass('Cancelled')).toBe('status-cancelled');
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AddPayrollComponent } from './add-payroll.component';
import { PayrollService } from '../../../services/payroll.service';
import { EmployeeService } from '../../../services/employee.service';

describe('AddPayrollComponent', () => {
  let component: AddPayrollComponent;
  let fixture: ComponentFixture<AddPayrollComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddPayrollComponent],
      providers: [provideRouter([]), PayrollService, EmployeeService]
    }).compileComponents();

    fixture = TestBed.createComponent(AddPayrollComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have employee names loaded', () => {
    expect(component.employeeNames.length).toBeGreaterThan(0);
  });

  it('should have month options', () => {
    expect(component.months.length).toBe(12);
    expect(component.months).toContain('January');
    expect(component.months).toContain('December');
  });

  it('should have payment method options', () => {
    expect(component.paymentMethods.length).toBeGreaterThan(0);
    expect(component.paymentMethods).toContain('Bank Transfer');
  });

  it('should calculate gross salary correctly', () => {
    component.payrollEntry.basicSalary = 50000;
    component.payrollEntry.hra = 10000;
    component.payrollEntry.da = 5000;
    component.payrollEntry.otherAllowances = 2000;
    expect(component.grossSalary).toBe(67000);
  });

  it('should calculate total deductions correctly', () => {
    component.payrollEntry.pf = 3000;
    component.payrollEntry.tax = 2000;
    component.payrollEntry.otherDeductions = 500;
    expect(component.totalDeductions).toBe(5500);
  });

  it('should calculate net salary correctly', () => {
    component.payrollEntry.basicSalary = 50000;
    component.payrollEntry.hra = 10000;
    component.payrollEntry.da = 5000;
    component.payrollEntry.otherAllowances = 2000;
    component.payrollEntry.pf = 3000;
    component.payrollEntry.tax = 2000;
    component.payrollEntry.otherDeductions = 500;
    expect(component.netSalary).toBe(61500);
  });

  it('should auto-fill employee details on selection', () => {
    component.payrollEntry.employeeName = 'Rahul Sharma';
    component.onEmployeeSelect();
    expect(component.payrollEntry.employeeId).toBe('EMP001');
    expect(component.payrollEntry.department).toBe('Engineering');
    expect(component.payrollEntry.basicSalary).toBeGreaterThan(0);
  });

  it('should not submit with empty required fields', () => {
    component.onSubmit();
    expect(component.successMessage).toBe('');
  });
});

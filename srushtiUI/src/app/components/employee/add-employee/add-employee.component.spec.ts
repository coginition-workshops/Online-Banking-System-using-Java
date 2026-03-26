import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AddEmployeeComponent } from './add-employee.component';
import { EmployeeService } from '../../../services/employee.service';

describe('AddEmployeeComponent', () => {
  let component: AddEmployeeComponent;
  let fixture: ComponentFixture<AddEmployeeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddEmployeeComponent],
      providers: [provideRouter([]), EmployeeService]
    }).compileComponents();

    fixture = TestBed.createComponent(AddEmployeeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have empty form fields initially', () => {
    expect(component.employeeEntry.employeeName).toBe('');
    expect(component.employeeEntry.employeeId).toBe('');
    expect(component.employeeEntry.department).toBe('');
    expect(component.employeeEntry.designation).toBe('');
    expect(component.employeeEntry.email).toBe('');
    expect(component.employeeEntry.phone).toBe('');
    expect(component.employeeEntry.salary).toBe(0);
  });

  it('should have department options', () => {
    expect(component.departments.length).toBeGreaterThan(0);
    expect(component.departments).toContain('Engineering');
    expect(component.departments).toContain('HR');
    expect(component.departments).toContain('Finance');
  });

  it('should have status options', () => {
    expect(component.statuses.length).toBeGreaterThan(0);
    expect(component.statuses).toContain('Active');
    expect(component.statuses).toContain('On Leave');
  });

  it('should not submit with empty required fields', () => {
    component.onSubmit();
    expect(component.successMessage).toBe('');
  });

  it('should submit valid employee data', () => {
    component.employeeEntry.employeeName = 'Test Employee';
    component.employeeEntry.employeeId = 'EMP100';
    component.employeeEntry.department = 'Engineering';
    component.employeeEntry.designation = 'Developer';
    component.employeeEntry.email = 'test@company.com';
    component.employeeEntry.phone = '9999999999';
    component.employeeEntry.joiningDate = '2026-03-25';
    component.employeeEntry.salary = 60000;
    component.employeeEntry.status = 'Active';

    component.onSubmit();
    expect(component.successMessage).toBe('Employee added successfully!');
  });

  it('should reset form after successful submission', () => {
    component.employeeEntry.employeeName = 'Test Employee';
    component.employeeEntry.employeeId = 'EMP100';
    component.employeeEntry.department = 'Engineering';
    component.employeeEntry.designation = 'Developer';
    component.employeeEntry.email = 'test@company.com';
    component.employeeEntry.phone = '9999999999';
    component.employeeEntry.joiningDate = '2026-03-25';
    component.employeeEntry.salary = 60000;
    component.employeeEntry.status = 'Active';

    component.onSubmit();
    expect(component.employeeEntry.employeeName).toBe('');
    expect(component.employeeEntry.employeeId).toBe('');
    expect(component.employeeEntry.salary).toBe(0);
  });
});

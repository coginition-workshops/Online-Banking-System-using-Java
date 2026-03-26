import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EmployeeListComponent } from './employee-list.component';
import { EmployeeService } from '../../../services/employee.service';

describe('EmployeeListComponent', () => {
  let component: EmployeeListComponent;
  let fixture: ComponentFixture<EmployeeListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeeListComponent],
      providers: [provideRouter([]), EmployeeService]
    }).compileComponents();

    fixture = TestBed.createComponent(EmployeeListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load employee data on init', () => {
    expect(component.employeeData.length).toBeGreaterThan(0);
  });

  it('should filter employees by search term', () => {
    component.searchTerm = 'Rahul';
    component.filterEmployees();
    expect(component.filteredEmployees.length).toBeGreaterThan(0);
    expect(component.filteredEmployees[0].employeeName).toContain('Rahul');
  });

  it('should filter employees by department', () => {
    component.selectedDepartment = 'Engineering';
    component.filterEmployees();
    component.filteredEmployees.forEach(e => {
      expect(e.department).toBe('Engineering');
    });
  });

  it('should filter employees by status', () => {
    component.selectedStatus = 'Active';
    component.filterEmployees();
    component.filteredEmployees.forEach(e => {
      expect(e.status).toBe('Active');
    });
  });

  it('should calculate total salary', () => {
    const total = component.getTotalSalary();
    expect(total).toBeGreaterThan(0);
  });

  it('should return status class', () => {
    expect(component.getStatusClass('Active')).toBe('status-active');
    expect(component.getStatusClass('On Leave')).toBe('status-on-leave');
    expect(component.getStatusClass('Resigned')).toBe('status-resigned');
    expect(component.getStatusClass('Terminated')).toBe('status-terminated');
  });
});

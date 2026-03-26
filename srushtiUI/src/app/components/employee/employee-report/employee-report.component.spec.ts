import { ComponentFixture, TestBed } from '@angular/core/testing';
import { EmployeeReportComponent } from './employee-report.component';
import { EmployeeService } from '../../../services/employee.service';

describe('EmployeeReportComponent', () => {
  let component: EmployeeReportComponent;
  let fixture: ComponentFixture<EmployeeReportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeeReportComponent],
      providers: [EmployeeService]
    }).compileComponents();

    fixture = TestBed.createComponent(EmployeeReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load report data on init', () => {
    expect(component.totalEmployees).toBeGreaterThan(0);
    expect(component.totalSalary).toBeGreaterThan(0);
    expect(component.activeCount).toBeGreaterThan(0);
  });

  it('should have department breakdown', () => {
    expect(component.departmentBreakdown.length).toBeGreaterThan(0);
  });

  it('should have status breakdown', () => {
    expect(component.statusBreakdown.length).toBeGreaterThan(0);
  });

  it('should calculate percentage correctly', () => {
    expect(component.getPercentage(50, 100)).toBe(50);
    expect(component.getPercentage(0, 100)).toBe(0);
    expect(component.getPercentage(50, 0)).toBe(0);
  });

  it('should return correct status class', () => {
    expect(component.getStatusClass('Active')).toBe('status-active');
    expect(component.getStatusClass('On Leave')).toBe('status-on-leave');
    expect(component.getStatusClass('Resigned')).toBe('status-resigned');
    expect(component.getStatusClass('Terminated')).toBe('status-terminated');
  });
});

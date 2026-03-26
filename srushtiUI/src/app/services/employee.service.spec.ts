import { TestBed } from '@angular/core/testing';
import { EmployeeService } from './employee.service';

describe('EmployeeService', () => {
  let service: EmployeeService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EmployeeService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return employee data as observable', (done) => {
    service.getEmployeeData().subscribe(data => {
      expect(data.length).toBeGreaterThan(0);
      expect(data[0].employeeName).toBeDefined();
      expect(data[0].employeeId).toBeDefined();
      expect(data[0].department).toBeDefined();
      done();
    });
  });

  it('should have initial employee data with correct structure', (done) => {
    service.getEmployeeData().subscribe(data => {
      const employee = data[0];
      expect(employee.id).toBe(1);
      expect(employee.employeeName).toBe('Rahul Sharma');
      expect(employee.employeeId).toBe('EMP001');
      expect(employee.department).toBe('Engineering');
      expect(employee.designation).toBe('Senior Developer');
      expect(employee.salary).toBe(85000);
      expect(employee.status).toBe('Active');
      done();
    });
  });

  it('should add a new employee', (done) => {
    const newEmployee = {
      employeeName: 'Test Employee',
      employeeId: 'EMP010',
      department: 'Engineering',
      designation: 'Developer',
      email: 'test@company.com',
      phone: '9999999999',
      joiningDate: '2026-03-25',
      salary: 60000,
      status: 'Active',
      remarks: 'Test'
    };

    service.addEmployee(newEmployee).subscribe(result => {
      expect(result.employeeName).toBe('Test Employee');
      expect(result.id).toBeGreaterThan(0);

      service.getEmployeeData().subscribe(data => {
        const found = data.find(e => e.employeeId === 'EMP010');
        expect(found).toBeTruthy();
        done();
      });
    });
  });

  it('should delete an employee', (done) => {
    let initialLength = 0;
    service.getEmployeeData().subscribe(data => { initialLength = data.length; });

    service.deleteEmployee(1).subscribe(result => {
      expect(result).toBeTrue();

      service.getEmployeeData().subscribe(data => {
        expect(data.length).toBeLessThan(initialLength + 1);
        expect(data.find(e => e.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate employee report', (done) => {
    service.getEmployeeReport().subscribe(report => {
      expect(report.totalEmployees).toBeGreaterThan(0);
      expect(report.totalSalary).toBeGreaterThan(0);
      expect(report.activeCount).toBeGreaterThan(0);
      expect(report.departmentBreakdown.length).toBeGreaterThan(0);
      expect(report.statusBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });

  it('should have department breakdown with correct structure', (done) => {
    service.getEmployeeReport().subscribe(report => {
      const dept = report.departmentBreakdown[0];
      expect(dept.department).toBeDefined();
      expect(dept.count).toBeGreaterThan(0);
      expect(dept.amount).toBeGreaterThan(0);
      done();
    });
  });

  it('should return active employee names', () => {
    const names = service.getEmployeeNames();
    expect(names.length).toBeGreaterThan(0);
    expect(names).toContain('Rahul Sharma');
  });

  it('should find employee by name', () => {
    const emp = service.getEmployeeByName('Rahul Sharma');
    expect(emp).toBeTruthy();
    expect(emp!.employeeId).toBe('EMP001');
    expect(emp!.department).toBe('Engineering');
  });

  it('should return undefined for non-existent employee name', () => {
    const emp = service.getEmployeeByName('Non Existent');
    expect(emp).toBeUndefined();
  });
});

import { TestBed } from '@angular/core/testing';
import { PayrollService } from './payroll.service';

describe('PayrollService', () => {
  let service: PayrollService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PayrollService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should return payroll data as observable', (done) => {
    service.getPayrollData().subscribe(data => {
      expect(data.length).toBeGreaterThan(0);
      expect(data[0].employeeName).toBeDefined();
      expect(data[0].grossSalary).toBeDefined();
      expect(data[0].netSalary).toBeDefined();
      done();
    });
  });

  it('should have initial payroll data with correct structure', (done) => {
    service.getPayrollData().subscribe(data => {
      const payroll = data[0];
      expect(payroll.id).toBe(1);
      expect(payroll.employeeName).toBe('Rahul Sharma');
      expect(payroll.employeeId).toBe('EMP001');
      expect(payroll.department).toBe('Engineering');
      expect(payroll.month).toBe('March');
      expect(payroll.year).toBe(2026);
      expect(payroll.status).toBe('Paid');
      done();
    });
  });

  it('should add a new payroll entry with auto-calculated fields', (done) => {
    const newPayroll = {
      employeeName: 'Test Employee',
      employeeId: 'EMP010',
      department: 'Engineering',
      month: 'April',
      year: 2026,
      basicSalary: 50000,
      hra: 10000,
      da: 5000,
      otherAllowances: 2000,
      pf: 3000,
      tax: 2000,
      otherDeductions: 500,
      paymentDate: '2026-04-30',
      paymentMethod: 'Bank Transfer',
      status: 'Paid',
      remarks: 'Test'
    };

    service.addPayroll(newPayroll).subscribe(result => {
      expect(result.employeeName).toBe('Test Employee');
      expect(result.grossSalary).toBe(67000);
      expect(result.totalDeductions).toBe(5500);
      expect(result.netSalary).toBe(61500);
      expect(result.id).toBeGreaterThan(0);
      done();
    });
  });

  it('should delete a payroll entry', (done) => {
    let initialLength = 0;
    service.getPayrollData().subscribe(data => { initialLength = data.length; });

    service.deletePayroll(1).subscribe(result => {
      expect(result).toBeTrue();

      service.getPayrollData().subscribe(data => {
        expect(data.length).toBeLessThan(initialLength + 1);
        expect(data.find(p => p.id === 1)).toBeUndefined();
        done();
      });
    });
  });

  it('should generate payroll report', (done) => {
    service.getPayrollReport().subscribe(report => {
      expect(report.totalPayrolls).toBeGreaterThan(0);
      expect(report.totalGrossSalary).toBeGreaterThan(0);
      expect(report.totalDeductions).toBeGreaterThan(0);
      expect(report.totalNetSalary).toBeGreaterThan(0);
      expect(report.departmentBreakdown.length).toBeGreaterThan(0);
      expect(report.monthlyBreakdown.length).toBeGreaterThan(0);
      expect(report.paymentMethodBreakdown.length).toBeGreaterThan(0);
      done();
    });
  });

  it('should have department breakdown with correct structure', (done) => {
    service.getPayrollReport().subscribe(report => {
      const dept = report.departmentBreakdown[0];
      expect(dept.department).toBeDefined();
      expect(dept.count).toBeGreaterThan(0);
      expect(dept.amount).toBeGreaterThan(0);
      done();
    });
  });

  it('should have monthly breakdown with correct structure', (done) => {
    service.getPayrollReport().subscribe(report => {
      const month = report.monthlyBreakdown[0];
      expect(month.month).toBeDefined();
      expect(month.count).toBeGreaterThan(0);
      expect(month.amount).toBeGreaterThan(0);
      done();
    });
  });
});

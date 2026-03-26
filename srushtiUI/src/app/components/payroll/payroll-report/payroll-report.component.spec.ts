import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PayrollReportComponent } from './payroll-report.component';
import { PayrollService } from '../../../services/payroll.service';

describe('PayrollReportComponent', () => {
  let component: PayrollReportComponent;
  let fixture: ComponentFixture<PayrollReportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PayrollReportComponent],
      providers: [PayrollService]
    }).compileComponents();

    fixture = TestBed.createComponent(PayrollReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load report data on init', () => {
    expect(component.totalPayrolls).toBeGreaterThan(0);
    expect(component.totalGrossSalary).toBeGreaterThan(0);
    expect(component.totalDeductions).toBeGreaterThan(0);
    expect(component.totalNetSalary).toBeGreaterThan(0);
  });

  it('should have department breakdown', () => {
    expect(component.departmentBreakdown.length).toBeGreaterThan(0);
  });

  it('should have monthly breakdown', () => {
    expect(component.monthlyBreakdown.length).toBeGreaterThan(0);
  });

  it('should have payment method breakdown', () => {
    expect(component.paymentMethodBreakdown.length).toBeGreaterThan(0);
  });

  it('should calculate percentage correctly', () => {
    expect(component.getPercentage(50, 100)).toBe(50);
    expect(component.getPercentage(0, 100)).toBe(0);
    expect(component.getPercentage(50, 0)).toBe(0);
  });
});

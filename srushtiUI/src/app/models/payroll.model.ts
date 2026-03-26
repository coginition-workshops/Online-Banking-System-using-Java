export interface PayrollData {
  id: number;
  employeeName: string;
  employeeId: string;
  department: string;
  month: string;
  year: number;
  basicSalary: number;
  hra: number;
  da: number;
  otherAllowances: number;
  grossSalary: number;
  pf: number;
  tax: number;
  otherDeductions: number;
  totalDeductions: number;
  netSalary: number;
  paymentDate: string;
  paymentMethod: string;
  status: string;
  remarks: string;
}

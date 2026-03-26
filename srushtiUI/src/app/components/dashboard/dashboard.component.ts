import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { SalesService } from '../../services/sales.service';
import { PurchaseService } from '../../services/purchase.service';
import { SalesReturnService } from '../../services/sales-return.service';
import { PurchaseReturnService } from '../../services/purchase-return.service';
import { StockService } from '../../services/stock.service';
import { EmployeeService } from '../../services/employee.service';
import { PayrollService } from '../../services/payroll.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  totalSales = 0;
  totalRevenue = 0;
  totalPurchases = 0;
  totalExpenditure = 0;
  totalSalesReturns = 0;
  totalSalesRefund = 0;
  totalPurchaseReturns = 0;
  totalPurchaseRefund = 0;
  totalStockItems = 0;
  totalStockValue = 0;
  totalEmployees = 0;
  totalSalaryExpense = 0;
  totalPayrolls = 0;
  totalNetSalary = 0;
  recentSales: { productName: string; customerName: string; totalAmount: number; salesDate: string }[] = [];
  recentPurchases: { productName: string; supplierName: string; totalAmount: number; purchaseDate: string }[] = [];

  constructor(
    public authService: AuthService,
    private salesService: SalesService,
    private purchaseService: PurchaseService,
    private salesReturnService: SalesReturnService,
    private purchaseReturnService: PurchaseReturnService,
    private stockService: StockService,
    private employeeService: EmployeeService,
    private payrollService: PayrollService
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();
  }

  private loadDashboardData(): void {
    this.salesService.getSalesData().subscribe({
      next: data => {
        this.totalSales = data.length;
        this.totalRevenue = data.reduce((sum, s) => sum + s.totalAmount, 0);
        this.recentSales = data
          .sort((a, b) => new Date(b.salesDate).getTime() - new Date(a.salesDate).getTime())
          .slice(0, 5)
          .map(s => ({
            productName: s.productName,
            customerName: s.customerName,
            totalAmount: s.totalAmount,
            salesDate: s.salesDate
          }));
      },
      error: () => {}
    });

    this.purchaseService.getPurchaseData().subscribe({
      next: data => {
        this.totalPurchases = data.length;
        this.totalExpenditure = data.reduce((sum, p) => sum + p.totalAmount, 0);
        this.recentPurchases = data
          .sort((a, b) => new Date(b.purchaseDate).getTime() - new Date(a.purchaseDate).getTime())
          .slice(0, 5)
          .map(p => ({
            productName: p.productName,
            supplierName: p.supplierName,
            totalAmount: p.totalAmount,
            purchaseDate: p.purchaseDate
          }));
      },
      error: () => {}
    });

    this.salesReturnService.getReturnData().subscribe({
      next: data => {
        this.totalSalesReturns = data.length;
        this.totalSalesRefund = data.reduce((sum, r) => sum + r.totalAmount, 0);
      },
      error: () => {}
    });

    this.purchaseReturnService.getReturnData().subscribe({
      next: data => {
        this.totalPurchaseReturns = data.length;
        this.totalPurchaseRefund = data.reduce((sum, r) => sum + r.totalAmount, 0);
      },
      error: () => {}
    });

    this.stockService.getStockData().subscribe({
      next: data => {
        this.totalStockItems = data.length;
        this.totalStockValue = data.reduce((sum, s) => sum + s.totalValue, 0);
      },
      error: () => {}
    });

    this.employeeService.getEmployeeData().subscribe({
      next: data => {
        this.totalEmployees = data.length;
        this.totalSalaryExpense = data.reduce((sum, e) => sum + e.salary, 0);
      },
      error: () => {}
    });

    this.payrollService.getPayrollData().subscribe({
      next: data => {
        this.totalPayrolls = data.length;
        this.totalNetSalary = data.reduce((sum, p) => sum + p.netSalary, 0);
      },
      error: () => {}
    });
  }
}

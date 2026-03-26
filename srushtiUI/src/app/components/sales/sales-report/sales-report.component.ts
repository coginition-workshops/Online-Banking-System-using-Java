import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SalesService } from '../../../services/sales.service';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../../../utils/report.utils';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-sales-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './sales-report.component.html',
  styleUrl: './sales-report.component.scss'
})
export class SalesReportComponent implements OnInit {
  totalSales = 0;
  totalRevenue = 0;
  categoryBreakdown: CategoryBreakdown[] = [];
  paymentMethodBreakdown: PaymentMethodBreakdown[] = [];

  constructor(private salesService: SalesService) {}

  ngOnInit(): void {
    this.salesService.getSalesReport().subscribe(report => {
      this.totalSales = report.totalSales;
      this.totalRevenue = report.totalRevenue;
      this.categoryBreakdown = report.categoryBreakdown;
      this.paymentMethodBreakdown = report.paymentMethodBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Sales Report',
      totalLabel: 'Total Sales Transactions',
      totalCount: this.totalSales,
      amountLabel: 'Total Revenue',
      totalAmount: this.totalRevenue,
      categoryBreakdown: this.categoryBreakdown,
      methodBreakdown: this.paymentMethodBreakdown,
      methodColumnHeader: 'Payment Method',
      amountColumnHeader: 'Revenue'
    });
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SalesService } from '../../../services/sales.service';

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
  categoryBreakdown: { category: string; count: number; revenue: number }[] = [];
  paymentMethodBreakdown: { method: string; count: number; revenue: number }[] = [];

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
}

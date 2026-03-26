import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SalesReturnService } from '../../../services/sales-return.service';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../../../utils/report.utils';

@Component({
  selector: 'app-sales-return-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './sales-return-report.component.html',
  styleUrl: './sales-return-report.component.scss'
})
export class SalesReturnReportComponent implements OnInit {
  totalReturns = 0;
  totalRefundAmount = 0;
  categoryBreakdown: CategoryBreakdown[] = [];
  refundMethodBreakdown: PaymentMethodBreakdown[] = [];

  constructor(private salesReturnService: SalesReturnService) {}

  ngOnInit(): void {
    this.salesReturnService.getReturnReport().subscribe(report => {
      this.totalReturns = report.totalReturns;
      this.totalRefundAmount = report.totalRefundAmount;
      this.categoryBreakdown = report.categoryBreakdown;
      this.refundMethodBreakdown = report.refundMethodBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PurchaseReturnService } from '../../../services/purchase-return.service';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../../../utils/report.utils';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-purchase-return-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './purchase-return-report.component.html',
  styleUrl: './purchase-return-report.component.scss'
})
export class PurchaseReturnReportComponent implements OnInit {
  totalReturns = 0;
  totalRefundAmount = 0;
  categoryBreakdown: CategoryBreakdown[] = [];
  refundMethodBreakdown: PaymentMethodBreakdown[] = [];

  constructor(private purchaseReturnService: PurchaseReturnService) {}

  ngOnInit(): void {
    this.purchaseReturnService.getReturnReport().subscribe(report => {
      this.totalReturns = report.totalReturns;
      this.totalRefundAmount = report.totalRefundAmount;
      this.categoryBreakdown = report.categoryBreakdown;
      this.refundMethodBreakdown = report.refundMethodBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Purchase Return Report',
      totalLabel: 'Total Purchase Returns',
      totalCount: this.totalReturns,
      amountLabel: 'Total Refund Amount',
      totalAmount: this.totalRefundAmount,
      categoryBreakdown: this.categoryBreakdown,
      methodBreakdown: this.refundMethodBreakdown,
      methodColumnHeader: 'Refund Method',
      amountColumnHeader: 'Refund Amount'
    });
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PurchaseService } from '../../../services/purchase.service';
import { CategoryBreakdown, PaymentMethodBreakdown } from '../../../utils/report.utils';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-purchase-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './purchase-report.component.html',
  styleUrl: './purchase-report.component.scss'
})
export class PurchaseReportComponent implements OnInit {
  totalPurchases = 0;
  totalExpenditure = 0;
  categoryBreakdown: CategoryBreakdown[] = [];
  paymentMethodBreakdown: PaymentMethodBreakdown[] = [];

  constructor(private purchaseService: PurchaseService) {}

  ngOnInit(): void {
    this.purchaseService.getPurchaseReport().subscribe(report => {
      this.totalPurchases = report.totalPurchases;
      this.totalExpenditure = report.totalExpenditure;
      this.categoryBreakdown = report.categoryBreakdown;
      this.paymentMethodBreakdown = report.paymentMethodBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Purchase Report',
      totalLabel: 'Total Purchase Transactions',
      totalCount: this.totalPurchases,
      amountLabel: 'Total Expenditure',
      totalAmount: this.totalExpenditure,
      categoryBreakdown: this.categoryBreakdown,
      methodBreakdown: this.paymentMethodBreakdown,
      methodColumnHeader: 'Payment Method',
      amountColumnHeader: 'Expenditure'
    });
  }
}

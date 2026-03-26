import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { StockService, LocationBreakdown, StatusBreakdown } from '../../../services/stock.service';
import { CategoryBreakdown } from '../../../utils/report.utils';
import { exportReportToExcel } from '../../../utils/excel-export.utils';

@Component({
  selector: 'app-stock-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stock-report.component.html',
  styleUrl: './stock-report.component.scss'
})
export class StockReportComponent implements OnInit {
  totalItems = 0;
  totalValue = 0;
  totalQuantity = 0;
  categoryBreakdown: CategoryBreakdown[] = [];
  locationBreakdown: LocationBreakdown[] = [];
  statusBreakdown: StatusBreakdown[] = [];

  constructor(private stockService: StockService) {}

  ngOnInit(): void {
    this.stockService.getStockReport().subscribe(report => {
      this.totalItems = report.totalItems;
      this.totalValue = report.totalValue;
      this.totalQuantity = report.totalQuantity;
      this.categoryBreakdown = report.categoryBreakdown;
      this.locationBreakdown = report.locationBreakdown;
      this.statusBreakdown = report.statusBreakdown;
    });
  }

  getPercentage(value: number, total: number): number {
    return total > 0 ? Math.round((value / total) * 100) : 0;
  }

  downloadExcel(): void {
    exportReportToExcel({
      reportTitle: 'Stock Report',
      totalLabel: 'Total Stock Items',
      totalCount: this.totalItems,
      amountLabel: 'Total Stock Value',
      totalAmount: this.totalValue,
      categoryBreakdown: this.categoryBreakdown,
      methodBreakdown: this.locationBreakdown.map(l => ({
        method: l.location,
        count: l.count,
        amount: l.amount
      })),
      methodColumnHeader: 'Location',
      amountColumnHeader: 'Value'
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'In Stock': return 'status-in-stock';
      case 'Low Stock': return 'status-low-stock';
      case 'Out of Stock': return 'status-out-of-stock';
      case 'Reserved': return 'status-reserved';
      default: return '';
    }
  }
}

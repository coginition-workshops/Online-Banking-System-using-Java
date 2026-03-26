import * as XLSX from 'xlsx';
import { CategoryBreakdown, PaymentMethodBreakdown } from './report.utils';

export interface ReportExportConfig {
  reportTitle: string;
  totalLabel: string;
  totalCount: number;
  amountLabel: string;
  totalAmount: number;
  categoryBreakdown: CategoryBreakdown[];
  methodBreakdown: PaymentMethodBreakdown[];
  methodColumnHeader: string;
  amountColumnHeader: string;
}

export function exportReportToExcel(config: ReportExportConfig): void {
  const wb = XLSX.utils.book_new();

  const summaryData = [
    [config.reportTitle],
    [],
    ['Summary'],
    [config.totalLabel, config.totalCount],
    [config.amountLabel, config.totalAmount],
    ['Average Value', config.totalCount > 0 ? Math.round(config.totalAmount / config.totalCount) : 0],
  ];
  const summarySheet = XLSX.utils.aoa_to_sheet(summaryData);
  summarySheet['!cols'] = [{ wch: 25 }, { wch: 20 }];
  XLSX.utils.book_append_sheet(wb, summarySheet, 'Summary');

  const categoryData = [
    ['Category Breakdown'],
    [],
    ['Category', 'Count', config.amountColumnHeader, 'Share (%)'],
    ...config.categoryBreakdown.map(item => [
      item.category,
      item.count,
      item.amount,
      config.totalAmount > 0 ? Math.round((item.amount / config.totalAmount) * 100) : 0
    ])
  ];
  const categorySheet = XLSX.utils.aoa_to_sheet(categoryData);
  categorySheet['!cols'] = [{ wch: 20 }, { wch: 10 }, { wch: 20 }, { wch: 12 }];
  XLSX.utils.book_append_sheet(wb, categorySheet, 'Category Breakdown');

  const methodData = [
    [config.methodColumnHeader + ' Breakdown'],
    [],
    [config.methodColumnHeader, 'Count', config.amountColumnHeader, 'Share (%)'],
    ...config.methodBreakdown.map(item => [
      item.method,
      item.count,
      item.amount,
      config.totalAmount > 0 ? Math.round((item.amount / config.totalAmount) * 100) : 0
    ])
  ];
  const methodSheet = XLSX.utils.aoa_to_sheet(methodData);
  methodSheet['!cols'] = [{ wch: 20 }, { wch: 10 }, { wch: 20 }, { wch: 12 }];
  XLSX.utils.book_append_sheet(wb, methodSheet, config.methodColumnHeader);

  const fileName = config.reportTitle.replace(/\s+/g, '_') + '.xls';
  XLSX.writeFile(wb, fileName, { bookType: 'xls' });
}

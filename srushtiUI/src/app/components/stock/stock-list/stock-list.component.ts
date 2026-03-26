import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StockService } from '../../../services/stock.service';
import { StockData } from '../../../models/stock.model';

@Component({
  selector: 'app-stock-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './stock-list.component.html',
  styleUrl: './stock-list.component.scss'
})
export class StockListComponent implements OnInit {
  stockData: StockData[] = [];
  filteredStock: StockData[] = [];
  searchTerm = '';
  selectedCategory = '';
  selectedStatus = '';
  categories: string[] = [];
  statuses: string[] = [];

  constructor(
    private stockService: StockService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.stockService.getStockData().subscribe(data => {
      this.stockData = data;
      this.filteredStock = data;
      this.categories = [...new Set(data.map(s => s.category))];
      this.statuses = [...new Set(data.map(s => s.status))];
      this.filterStock();
    });
  }

  filterStock(): void {
    this.filteredStock = this.stockData.filter(stock => {
      const matchesSearch = !this.searchTerm ||
        stock.productName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        stock.supplierName.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesCategory = !this.selectedCategory || stock.category === this.selectedCategory;
      const matchesStatus = !this.selectedStatus || stock.status === this.selectedStatus;
      return matchesSearch && matchesCategory && matchesStatus;
    });
  }

  deleteStock(id: number): void {
    if (confirm('Are you sure you want to delete this stock entry?')) {
      this.stockService.deleteStockData(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddStock(): void {
    this.router.navigate(['/stock/add']);
  }

  getTotalValue(): number {
    return this.filteredStock.reduce((sum, s) => sum + s.totalValue, 0);
  }

  getTotalQuantity(): number {
    return this.filteredStock.reduce((sum, s) => sum + s.quantity, 0);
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

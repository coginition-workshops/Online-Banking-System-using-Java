import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SalesService } from '../../../services/sales.service';
import { SalesData } from '../../../models/sales.model';

@Component({
  selector: 'app-list-sales',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './list-sales.component.html',
  styleUrl: './list-sales.component.scss'
})
export class ListSalesComponent implements OnInit {
  salesData: SalesData[] = [];
  filteredSales: SalesData[] = [];
  searchTerm = '';
  selectedCategory = '';
  categories: string[] = [];

  constructor(
    private salesService: SalesService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.salesService.getSalesData().subscribe(data => {
      this.salesData = data;
      this.filteredSales = data;
      this.categories = [...new Set(data.map(s => s.category))];
      this.filterSales();
    });
  }

  filterSales(): void {
    this.filteredSales = this.salesData.filter(sale => {
      const matchesSearch = !this.searchTerm ||
        sale.productName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        sale.customerName.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesCategory = !this.selectedCategory || sale.category === this.selectedCategory;
      return matchesSearch && matchesCategory;
    });
  }

  deleteSale(id: number): void {
    if (confirm('Are you sure you want to delete this sales entry?')) {
      this.salesService.deleteSalesData(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddSales(): void {
    this.router.navigate(['/sales/add']);
  }

  getTotalAmount(): number {
    return this.filteredSales.reduce((sum, s) => sum + s.totalAmount, 0);
  }
}

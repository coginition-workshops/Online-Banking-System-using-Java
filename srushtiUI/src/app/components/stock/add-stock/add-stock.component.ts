import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StockService } from '../../../services/stock.service';

@Component({
  selector: 'app-add-stock',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-stock.component.html',
  styleUrl: './add-stock.component.scss'
})
export class AddStockComponent {
  successMessage = '';
  errorMessage = '';

  stockEntry = {
    productName: '',
    category: '',
    quantity: 0,
    unitPrice: 0,
    supplierName: '',
    location: '',
    stockDate: '',
    status: '',
    remarks: ''
  };

  categories = ['Electronics', 'Furniture', 'Stationery', 'Clothing', 'Food & Beverages', 'Other'];
  locations = ['Warehouse A', 'Warehouse B', 'Warehouse C', 'Store Front', 'Other'];
  statuses = ['In Stock', 'Low Stock', 'Out of Stock', 'Reserved'];

  constructor(
    private stockService: StockService,
    private router: Router
  ) {}

  get totalValue(): number {
    return this.stockEntry.quantity * this.stockEntry.unitPrice;
  }

  onSubmit(): void {
    if (!this.stockEntry.productName || !this.stockEntry.category || this.stockEntry.quantity < 0 ||
        !this.stockEntry.unitPrice || !this.stockEntry.supplierName || !this.stockEntry.location ||
        !this.stockEntry.stockDate || !this.stockEntry.status) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.stockService.addStockData(this.stockEntry).subscribe({
      next: () => {
        this.successMessage = 'Stock entry added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add stock entry. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/stock/list']);
  }

  private resetForm(): void {
    this.stockEntry = {
      productName: '',
      category: '',
      quantity: 0,
      unitPrice: 0,
      supplierName: '',
      location: '',
      stockDate: '',
      status: '',
      remarks: ''
    };
  }
}

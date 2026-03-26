import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SalesService } from '../../../services/sales.service';

@Component({
  selector: 'app-add-sales',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-sales.component.html',
  styleUrl: './add-sales.component.scss'
})
export class AddSalesComponent {
  successMessage = '';
  errorMessage = '';

  salesEntry = {
    productName: '',
    category: '',
    quantity: 0,
    unitPrice: 0,
    customerName: '',
    salesDate: '',
    paymentMethod: '',
    remarks: ''
  };

  categories = ['Electronics', 'Furniture', 'Stationery', 'Clothing', 'Food & Beverages', 'Other'];
  paymentMethods = ['Cash', 'Credit Card', 'Debit Card', 'Bank Transfer', 'UPI', 'Cheque'];

  constructor(
    private salesService: SalesService,
    private router: Router
  ) {}

  get totalAmount(): number {
    return this.salesEntry.quantity * this.salesEntry.unitPrice;
  }

  onSubmit(): void {
    if (!this.salesEntry.productName || !this.salesEntry.category || !this.salesEntry.quantity ||
        !this.salesEntry.unitPrice || !this.salesEntry.customerName || !this.salesEntry.salesDate ||
        !this.salesEntry.paymentMethod) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.salesService.addSalesData(this.salesEntry).subscribe({
      next: () => {
        this.successMessage = 'Sales data added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add sales data. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/sales/list']);
  }

  private resetForm(): void {
    this.salesEntry = {
      productName: '',
      category: '',
      quantity: 0,
      unitPrice: 0,
      customerName: '',
      salesDate: '',
      paymentMethod: '',
      remarks: ''
    };
  }
}

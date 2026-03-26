import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SalesReturnService } from '../../../services/sales-return.service';

@Component({
  selector: 'app-add-sales-return',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-sales-return.component.html',
  styleUrl: './add-sales-return.component.scss'
})
export class AddSalesReturnComponent {
  successMessage = '';
  errorMessage = '';

  returnEntry = {
    productName: '',
    category: '',
    quantity: 0,
    unitPrice: 0,
    customerName: '',
    returnDate: '',
    reason: '',
    refundMethod: '',
    remarks: ''
  };

  categories = ['Electronics', 'Furniture', 'Stationery', 'Clothing', 'Food & Beverages', 'Other'];
  reasons = ['Defective product', 'Wrong item delivered', 'Damaged in transit', 'Not as described', 'Customer changed mind', 'Other'];
  refundMethods = ['Cash', 'Credit Card', 'Debit Card', 'Bank Transfer', 'UPI', 'Cheque', 'Store Credit'];

  constructor(
    private salesReturnService: SalesReturnService,
    private router: Router
  ) {}

  get totalAmount(): number {
    return this.returnEntry.quantity * this.returnEntry.unitPrice;
  }

  onSubmit(): void {
    if (!this.returnEntry.productName || !this.returnEntry.category || !this.returnEntry.quantity ||
        !this.returnEntry.unitPrice || !this.returnEntry.customerName || !this.returnEntry.returnDate ||
        !this.returnEntry.reason || !this.returnEntry.refundMethod) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.salesReturnService.addReturnData(this.returnEntry).subscribe({
      next: () => {
        this.successMessage = 'Sales return added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add sales return. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/sales-return/list']);
  }

  private resetForm(): void {
    this.returnEntry = {
      productName: '',
      category: '',
      quantity: 0,
      unitPrice: 0,
      customerName: '',
      returnDate: '',
      reason: '',
      refundMethod: '',
      remarks: ''
    };
  }
}

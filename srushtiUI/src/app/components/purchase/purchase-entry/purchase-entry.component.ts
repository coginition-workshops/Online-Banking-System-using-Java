import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PurchaseService } from '../../../services/purchase.service';

@Component({
  selector: 'app-purchase-entry',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './purchase-entry.component.html',
  styleUrl: './purchase-entry.component.scss'
})
export class PurchaseEntryComponent {
  successMessage = '';
  errorMessage = '';

  purchaseEntry = {
    productName: '',
    category: '',
    quantity: 0,
    unitPrice: 0,
    supplierName: '',
    purchaseDate: '',
    paymentMethod: '',
    remarks: ''
  };

  categories = ['Raw Materials', 'Packaging', 'Stationery', 'Equipment', 'Consumables', 'Other'];
  paymentMethods = ['Cash', 'Credit Card', 'Debit Card', 'Bank Transfer', 'UPI', 'Cheque'];

  constructor(
    private purchaseService: PurchaseService,
    private router: Router
  ) {}

  get totalAmount(): number {
    return this.purchaseEntry.quantity * this.purchaseEntry.unitPrice;
  }

  onSubmit(): void {
    if (!this.purchaseEntry.productName || !this.purchaseEntry.category || !this.purchaseEntry.quantity ||
        !this.purchaseEntry.unitPrice || !this.purchaseEntry.supplierName || !this.purchaseEntry.purchaseDate ||
        !this.purchaseEntry.paymentMethod) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.purchaseService.addPurchaseData(this.purchaseEntry).subscribe({
      next: () => {
        this.successMessage = 'Purchase entry added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add purchase entry. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/purchase/list']);
  }

  private resetForm(): void {
    this.purchaseEntry = {
      productName: '',
      category: '',
      quantity: 0,
      unitPrice: 0,
      supplierName: '',
      purchaseDate: '',
      paymentMethod: '',
      remarks: ''
    };
  }
}

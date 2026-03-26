import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PurchaseReturnService } from '../../../services/purchase-return.service';

@Component({
  selector: 'app-add-purchase-return',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-purchase-return.component.html',
  styleUrl: './add-purchase-return.component.scss'
})
export class AddPurchaseReturnComponent {
  successMessage = '';
  errorMessage = '';

  returnEntry = {
    productName: '',
    category: '',
    quantity: 0,
    unitPrice: 0,
    supplierName: '',
    returnDate: '',
    reason: '',
    refundMethod: '',
    remarks: ''
  };

  categories = ['Raw Materials', 'Packaging', 'Stationery', 'Equipment', 'Consumables', 'Other'];
  reasons = ['Quality issue', 'Damaged in transit', 'Wrong item received', 'Expired product', 'Excess quantity', 'Other'];
  refundMethods = ['Cash', 'Credit Card', 'Debit Card', 'Bank Transfer', 'UPI', 'Cheque', 'Credit Note'];

  constructor(
    private purchaseReturnService: PurchaseReturnService,
    private router: Router
  ) {}

  get totalAmount(): number {
    return this.returnEntry.quantity * this.returnEntry.unitPrice;
  }

  onSubmit(): void {
    if (!this.returnEntry.productName || !this.returnEntry.category || !this.returnEntry.quantity ||
        !this.returnEntry.unitPrice || !this.returnEntry.supplierName || !this.returnEntry.returnDate ||
        !this.returnEntry.reason || !this.returnEntry.refundMethod) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.purchaseReturnService.addReturnData(this.returnEntry).subscribe({
      next: () => {
        this.successMessage = 'Purchase return added successfully!';
        this.errorMessage = '';
        this.resetForm();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Failed to add purchase return. Please try again.';
      }
    });
  }

  goToList(): void {
    this.router.navigate(['/purchase-return/list']);
  }

  private resetForm(): void {
    this.returnEntry = {
      productName: '',
      category: '',
      quantity: 0,
      unitPrice: 0,
      supplierName: '',
      returnDate: '',
      reason: '',
      refundMethod: '',
      remarks: ''
    };
  }
}

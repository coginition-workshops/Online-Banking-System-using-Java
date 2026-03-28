import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-billing',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h4><i class="bi bi-receipt me-2"></i>Billing</h4>
      <button class="btn btn-primary" (click)="showForm = !showForm">
        <i class="bi bi-plus-lg me-1"></i> {{ showForm ? 'Cancel' : 'Generate Bill' }}
      </button>
    </div>

    <div *ngIf="showForm" class="card mb-4">
      <div class="card-header bg-primary text-white">Generate Bill from Sale</div>
      <div class="card-body">
        <div class="row mb-3">
          <div class="col-md-6">
            <label class="form-label">Select Sale</label>
            <select class="form-select" [(ngModel)]="selectedSaleId">
              <option value="">Select Sale</option>
              <option *ngFor="let s of sales" [value]="s.id">{{ s.invoiceNumber }} - {{ s.customerName }} ({{ s.totalAmount | currency:'INR' }})</option>
            </select>
          </div>
          <div class="col-md-3">
            <label class="form-label">Tax Rate (%)</label>
            <input type="number" class="form-control" [(ngModel)]="taxRate" min="0" max="100">
          </div>
          <div class="col-md-3 d-flex align-items-end">
            <button class="btn btn-success w-100" (click)="generateBill()" [disabled]="saving || !selectedSaleId">
              <span *ngIf="saving" class="spinner-border spinner-border-sm me-1"></span>
              Generate Bill
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Bills List -->
    <div class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Bill #</th><th>Invoice #</th><th>Customer</th><th>Subtotal</th><th>Tax</th><th>Total</th><th>Date</th><th>Action</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let b of bills">
              <td>{{ b.billNumber }}</td>
              <td>{{ b.invoiceNumber }}</td>
              <td>{{ b.customerName }}</td>
              <td>{{ b.subTotal | currency:'INR' }}</td>
              <td>{{ b.taxAmount | currency:'INR' }}</td>
              <td class="fw-bold">{{ b.totalAmount | currency:'INR' }}</td>
              <td>{{ b.billDate | date:'mediumDate' }}</td>
              <td>
                <button class="btn btn-sm btn-outline-primary" (click)="viewBill(b)"><i class="bi bi-eye"></i></button>
                <button class="btn btn-sm btn-outline-secondary ms-1" (click)="printBill(b)"><i class="bi bi-printer"></i></button>
              </td>
            </tr>
            <tr *ngIf="!bills.length"><td colspan="8" class="text-center text-muted py-3">No bills found</td></tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Bill Detail Modal -->
    <div *ngIf="selectedBill" class="modal d-block" style="background: rgba(0,0,0,0.5);" (click)="selectedBill = null">
      <div class="modal-dialog modal-lg" (click)="$event.stopPropagation()">
        <div class="modal-content" id="printArea">
          <div class="modal-header">
            <h5 class="modal-title">Bill #{{ selectedBill.billNumber }}</h5>
            <button type="button" class="btn-close" (click)="selectedBill = null"></button>
          </div>
          <div class="modal-body">
            <div class="text-center mb-4">
              <h3>Ikkulath Fashions</h3>
              <p class="text-muted">Fashion Store Management</p>
              <hr>
            </div>
            <div class="row mb-3">
              <div class="col-6">
                <strong>Bill To:</strong><br>
                {{ selectedBill.customerName }}<br>
              </div>
              <div class="col-6 text-end">
                <strong>Bill #:</strong> {{ selectedBill.billNumber }}<br>
                <strong>Invoice #:</strong> {{ selectedBill.invoiceNumber }}<br>
                <strong>Date:</strong> {{ selectedBill.billDate | date:'mediumDate' }}
              </div>
            </div>
            <table class="table table-bordered">
              <thead class="table-light">
                <tr><th>Product</th><th>Qty</th><th>Price</th><th>Total</th></tr>
              </thead>
              <tbody>
                <tr *ngFor="let item of selectedBill.items">
                  <td>{{ item.productName }}</td>
                  <td>{{ item.quantity }}</td>
                  <td>{{ item.unitPrice | currency:'INR' }}</td>
                  <td>{{ item.totalPrice | currency:'INR' }}</td>
                </tr>
              </tbody>
              <tfoot>
                <tr><td colspan="3" class="text-end">Subtotal:</td><td>{{ selectedBill.subTotal | currency:'INR' }}</td></tr>
                <tr><td colspan="3" class="text-end">Tax ({{ selectedBill.taxRate }}%):</td><td>{{ selectedBill.taxAmount | currency:'INR' }}</td></tr>
                <tr class="fw-bold"><td colspan="3" class="text-end">Total:</td><td>{{ selectedBill.totalAmount | currency:'INR' }}</td></tr>
              </tfoot>
            </table>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" (click)="selectedBill = null">Close</button>
            <button class="btn btn-primary" (click)="printBill(selectedBill)"><i class="bi bi-printer me-1"></i>Print</button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class BillingComponent implements OnInit {
  bills: any[] = [];
  sales: any[] = [];
  showForm = false;
  saving = false;
  selectedSaleId = '';
  taxRate = 18;
  selectedBill: any = null;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadBills();
    this.api.getSales().subscribe(r => { if (r.success) this.sales = r.data; });
  }

  loadBills(): void { this.api.getBills().subscribe(r => { if (r.success) this.bills = r.data; }); }

  generateBill(): void {
    this.saving = true;
    this.api.createBill({ saleId: Number(this.selectedSaleId), taxRate: this.taxRate }).subscribe({
      next: (r) => { this.saving = false; if (r.success) { this.showForm = false; this.loadBills(); this.selectedSaleId = ''; } },
      error: () => this.saving = false
    });
  }

  viewBill(bill: any): void {
    this.api.getBillById(bill.id).subscribe(r => { if (r.success) this.selectedBill = r.data; });
  }

  printBill(bill: any): void {
    const printContent = document.getElementById('printArea');
    if (printContent) {
      const w = window.open('', '_blank');
      if (w) {
        w.document.write('<html><head><title>Bill</title><link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"></head><body class="p-4">');
        w.document.write(printContent.innerHTML);
        w.document.write('</body></html>');
        w.document.close();
        w.print();
      }
    }
  }
}

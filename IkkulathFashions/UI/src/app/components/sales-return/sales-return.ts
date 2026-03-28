import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-sales-return',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h4><i class="bi bi-arrow-return-left me-2"></i>Sales Returns</h4>
      <button class="btn btn-primary" (click)="showForm = !showForm">
        <i class="bi bi-plus-lg me-1"></i> {{ showForm ? 'Cancel' : 'New Return' }}
      </button>
    </div>

    <div *ngIf="showForm" class="card mb-4">
      <div class="card-header bg-warning text-dark">Create Sales Return</div>
      <div class="card-body">
        <div class="row mb-3">
          <div class="col-md-4">
            <label class="form-label">Sale (Invoice)</label>
            <select class="form-select" [(ngModel)]="newReturn.saleId" (change)="onSaleChange()">
              <option value="">Select Sale</option>
              <option *ngFor="let s of sales" [value]="s.id">{{ s.invoiceNumber }} - {{ s.customerName }}</option>
            </select>
          </div>
          <div class="col-md-4">
            <label class="form-label">Return Date</label>
            <input type="date" class="form-control" [(ngModel)]="newReturn.returnDate">
          </div>
          <div class="col-md-4">
            <label class="form-label">Reason</label>
            <input type="text" class="form-control" [(ngModel)]="newReturn.reason" placeholder="Reason for return">
          </div>
        </div>

        <h6>Return Items</h6>
        <div *ngFor="let item of newReturn.items; let i = index" class="row mb-2 align-items-end">
          <div class="col-md-4">
            <select class="form-select" [(ngModel)]="item.productId" (change)="onReturnProductChange(item)">
              <option value="">Select Product</option>
              <option *ngFor="let p of products" [value]="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.quantity" placeholder="Qty" min="1" (change)="calcReturnTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.unitPrice" placeholder="Price" (change)="calcReturnTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [value]="item.totalPrice" readonly>
          </div>
          <div class="col-md-2">
            <button class="btn btn-danger btn-sm" (click)="removeReturnItem(i)"><i class="bi bi-trash"></i></button>
          </div>
        </div>
        <button class="btn btn-outline-secondary btn-sm mb-3" (click)="addReturnItem()"><i class="bi bi-plus"></i> Add Item</button>

        <div class="d-flex justify-content-between">
          <h5>Total Refund: {{ getReturnTotal() | currency:'INR' }}</h5>
          <button class="btn btn-warning" (click)="submitReturn()" [disabled]="saving">Save Return</button>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Return #</th><th>Invoice #</th><th>Customer</th><th>Date</th><th>Amount</th><th>Reason</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let r of returns">
              <td>{{ r.returnNumber }}</td>
              <td>{{ r.invoiceNumber }}</td>
              <td>{{ r.customerName }}</td>
              <td>{{ r.returnDate | date:'mediumDate' }}</td>
              <td>{{ r.totalAmount | currency:'INR' }}</td>
              <td>{{ r.reason }}</td>
            </tr>
            <tr *ngIf="!returns.length"><td colspan="6" class="text-center text-muted py-3">No returns found</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class SalesReturnComponent implements OnInit {
  returns: any[] = [];
  sales: any[] = [];
  products: any[] = [];
  showForm = false;
  saving = false;
  newReturn: any = { saleId: '', returnDate: new Date().toISOString().split('T')[0], reason: '', items: [{ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }] };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadReturns();
    this.api.getSales().subscribe(r => { if (r.success) this.sales = r.data; });
    this.api.getProducts().subscribe(r => { if (r.success) this.products = r.data; });
  }

  loadReturns(): void { this.api.getSalesReturns().subscribe(r => { if (r.success) this.returns = r.data; }); }
  onSaleChange(): void {}
  onReturnProductChange(item: any): void {
    const p = this.products.find(x => x.id == item.productId);
    if (p) { item.unitPrice = p.unitPrice; this.calcReturnTotal(item); }
  }
  calcReturnTotal(item: any): void { item.totalPrice = item.quantity * item.unitPrice; }
  getReturnTotal(): number { return this.newReturn.items.reduce((s: number, i: any) => s + (i.totalPrice || 0), 0); }
  addReturnItem(): void { this.newReturn.items.push({ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }); }
  removeReturnItem(i: number): void { if (this.newReturn.items.length > 1) this.newReturn.items.splice(i, 1); }

  submitReturn(): void {
    this.saving = true;
    const payload = { ...this.newReturn, saleId: Number(this.newReturn.saleId), items: this.newReturn.items.map((i: any) => ({ ...i, productId: Number(i.productId) })) };
    this.api.createSalesReturn(payload).subscribe({
      next: (r) => { this.saving = false; if (r.success) { this.showForm = false; this.loadReturns(); } },
      error: () => this.saving = false
    });
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-sales',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h4><i class="bi bi-cart-check me-2"></i>Sales</h4>
      <button class="btn btn-primary" (click)="showForm = !showForm">
        <i class="bi bi-plus-lg me-1"></i> {{ showForm ? 'Cancel' : 'New Sale' }}
      </button>
    </div>

    <!-- New Sale Form -->
    <div *ngIf="showForm" class="card mb-4">
      <div class="card-header bg-primary text-white">Create New Sale</div>
      <div class="card-body">
        <div class="row mb-3">
          <div class="col-md-4">
            <label class="form-label">Customer</label>
            <select class="form-select" [(ngModel)]="newSale.customerId">
              <option value="">Select Customer</option>
              <option *ngFor="let c of customers" [value]="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="col-md-4">
            <label class="form-label">Sale Date</label>
            <input type="date" class="form-control" [(ngModel)]="newSale.saleDate">
          </div>
        </div>

        <h6>Items</h6>
        <div *ngFor="let item of newSale.items; let i = index" class="row mb-2 align-items-end">
          <div class="col-md-4">
            <select class="form-select" [(ngModel)]="item.productId" (change)="onProductChange(item)">
              <option value="">Select Product</option>
              <option *ngFor="let p of products" [value]="p.id">{{ p.name }} ({{ p.unitPrice | currency:'INR' }})</option>
            </select>
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.quantity" placeholder="Qty" min="1" (change)="calcItemTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.unitPrice" placeholder="Price" (change)="calcItemTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [value]="item.totalPrice" readonly>
          </div>
          <div class="col-md-2">
            <button class="btn btn-danger btn-sm" (click)="removeItem(i)"><i class="bi bi-trash"></i></button>
          </div>
        </div>
        <button class="btn btn-outline-secondary btn-sm mb-3" (click)="addItem()"><i class="bi bi-plus"></i> Add Item</button>

        <div class="d-flex justify-content-between align-items-center">
          <h5>Total: {{ getTotal() | currency:'INR' }}</h5>
          <button class="btn btn-success" (click)="submitSale()" [disabled]="saving">
            <span *ngIf="saving" class="spinner-border spinner-border-sm me-1"></span>
            Save Sale
          </button>
        </div>
      </div>
    </div>

    <!-- Sales List -->
    <div class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr>
              <th>Invoice #</th>
              <th>Customer</th>
              <th>Date</th>
              <th>Total</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let sale of sales">
              <td>{{ sale.invoiceNumber }}</td>
              <td>{{ sale.customerName }}</td>
              <td>{{ sale.saleDate | date:'mediumDate' }}</td>
              <td>{{ sale.totalAmount | currency:'INR' }}</td>
              <td><span class="badge bg-success">Completed</span></td>
            </tr>
            <tr *ngIf="!sales.length">
              <td colspan="5" class="text-center text-muted py-3">No sales found</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class SalesComponent implements OnInit {
  sales: any[] = [];
  customers: any[] = [];
  products: any[] = [];
  showForm = false;
  saving = false;
  newSale: any = { customerId: '', saleDate: new Date().toISOString().split('T')[0], items: [{ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }] };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadSales();
    this.api.getCustomers().subscribe(r => { if (r.success) this.customers = r.data; });
    this.api.getProducts().subscribe(r => { if (r.success) this.products = r.data; });
  }

  loadSales(): void {
    this.api.getSales().subscribe(r => { if (r.success) this.sales = r.data; });
  }

  onProductChange(item: any): void {
    const product = this.products.find(p => p.id == item.productId);
    if (product) { item.unitPrice = product.unitPrice; this.calcItemTotal(item); }
  }

  calcItemTotal(item: any): void { item.totalPrice = item.quantity * item.unitPrice; }
  getTotal(): number { return this.newSale.items.reduce((s: number, i: any) => s + (i.totalPrice || 0), 0); }
  addItem(): void { this.newSale.items.push({ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }); }
  removeItem(i: number): void { if (this.newSale.items.length > 1) this.newSale.items.splice(i, 1); }

  submitSale(): void {
    this.saving = true;
    const payload = { ...this.newSale, customerId: Number(this.newSale.customerId), items: this.newSale.items.map((i: any) => ({ ...i, productId: Number(i.productId) })) };
    this.api.createSale(payload).subscribe({
      next: (r) => { this.saving = false; if (r.success) { this.showForm = false; this.loadSales(); this.resetForm(); } },
      error: () => this.saving = false
    });
  }

  resetForm(): void {
    this.newSale = { customerId: '', saleDate: new Date().toISOString().split('T')[0], items: [{ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }] };
  }
}

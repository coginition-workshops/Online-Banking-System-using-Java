import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-purchase',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h4><i class="bi bi-bag me-2"></i>Purchases</h4>
      <button class="btn btn-primary" (click)="showForm = !showForm">
        <i class="bi bi-plus-lg me-1"></i> {{ showForm ? 'Cancel' : 'New Purchase' }}
      </button>
    </div>

    <div *ngIf="showForm" class="card mb-4">
      <div class="card-header bg-success text-white">Create New Purchase</div>
      <div class="card-body">
        <div class="row mb-3">
          <div class="col-md-4">
            <label class="form-label">Supplier</label>
            <select class="form-select" [(ngModel)]="newPurchase.supplierId">
              <option value="">Select Supplier</option>
              <option *ngFor="let s of suppliers" [value]="s.id">{{ s.name }}</option>
            </select>
          </div>
          <div class="col-md-4">
            <label class="form-label">Purchase Date</label>
            <input type="date" class="form-control" [(ngModel)]="newPurchase.purchaseDate">
          </div>
        </div>

        <h6>Items</h6>
        <div *ngFor="let item of newPurchase.items; let i = index" class="row mb-2 align-items-end">
          <div class="col-md-4">
            <select class="form-select" [(ngModel)]="item.productId" (change)="onProductChange(item)">
              <option value="">Select Product</option>
              <option *ngFor="let p of products" [value]="p.id">{{ p.name }}</option>
            </select>
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.quantity" placeholder="Qty" min="1" (change)="calcItemTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [(ngModel)]="item.unitPrice" placeholder="Cost" (change)="calcItemTotal(item)">
          </div>
          <div class="col-md-2">
            <input type="number" class="form-control" [value]="item.totalPrice" readonly>
          </div>
          <div class="col-md-2">
            <button class="btn btn-danger btn-sm" (click)="removeItem(i)"><i class="bi bi-trash"></i></button>
          </div>
        </div>
        <button class="btn btn-outline-secondary btn-sm mb-3" (click)="addItem()"><i class="bi bi-plus"></i> Add Item</button>

        <div class="d-flex justify-content-between">
          <h5>Total: {{ getTotal() | currency:'INR' }}</h5>
          <button class="btn btn-success" (click)="submitPurchase()" [disabled]="saving">Save Purchase</button>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>PO Number</th><th>Supplier</th><th>Date</th><th>Total</th><th>Status</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let p of purchases">
              <td>{{ p.purchaseNumber }}</td>
              <td>{{ p.supplierName }}</td>
              <td>{{ p.purchaseDate | date:'mediumDate' }}</td>
              <td>{{ p.totalAmount | currency:'INR' }}</td>
              <td><span class="badge bg-success">Completed</span></td>
            </tr>
            <tr *ngIf="!purchases.length"><td colspan="5" class="text-center text-muted py-3">No purchases found</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class PurchaseComponent implements OnInit {
  purchases: any[] = [];
  suppliers: any[] = [];
  products: any[] = [];
  showForm = false;
  saving = false;
  newPurchase: any = { supplierId: '', purchaseDate: new Date().toISOString().split('T')[0], items: [{ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }] };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadPurchases();
    this.api.getSuppliers().subscribe(r => { if (r.success) this.suppliers = r.data; });
    this.api.getProducts().subscribe(r => { if (r.success) this.products = r.data; });
  }

  loadPurchases(): void { this.api.getPurchases().subscribe(r => { if (r.success) this.purchases = r.data; }); }

  onProductChange(item: any): void {
    const p = this.products.find(x => x.id == item.productId);
    if (p) { item.unitPrice = p.unitPrice; this.calcItemTotal(item); }
  }
  calcItemTotal(item: any): void { item.totalPrice = item.quantity * item.unitPrice; }
  getTotal(): number { return this.newPurchase.items.reduce((s: number, i: any) => s + (i.totalPrice || 0), 0); }
  addItem(): void { this.newPurchase.items.push({ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }); }
  removeItem(i: number): void { if (this.newPurchase.items.length > 1) this.newPurchase.items.splice(i, 1); }

  submitPurchase(): void {
    this.saving = true;
    const payload = { ...this.newPurchase, supplierId: Number(this.newPurchase.supplierId), items: this.newPurchase.items.map((i: any) => ({ ...i, productId: Number(i.productId) })) };
    this.api.createPurchase(payload).subscribe({
      next: (r) => { this.saving = false; if (r.success) { this.showForm = false; this.loadPurchases(); this.resetForm(); } },
      error: () => this.saving = false
    });
  }

  resetForm(): void {
    this.newPurchase = { supplierId: '', purchaseDate: new Date().toISOString().split('T')[0], items: [{ productId: '', quantity: 1, unitPrice: 0, totalPrice: 0 }] };
  }
}

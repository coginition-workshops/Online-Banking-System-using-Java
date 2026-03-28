import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-stock',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h4 class="mb-4"><i class="bi bi-box-seam me-2"></i>Stock Management</h4>

    <ul class="nav nav-tabs mb-3">
      <li class="nav-item">
        <a class="nav-link" [class.active]="activeTab === 'all'" (click)="activeTab = 'all'" role="button">All Stock</a>
      </li>
      <li class="nav-item">
        <a class="nav-link" [class.active]="activeTab === 'low'" (click)="activeTab = 'low'; loadLowStock()" role="button">
          Low Stock <span class="badge bg-danger ms-1" *ngIf="lowStock.length">{{ lowStock.length }}</span>
        </a>
      </li>
      <li class="nav-item">
        <a class="nav-link" [class.active]="activeTab === 'movements'" (click)="activeTab = 'movements'; loadMovements()" role="button">Movements</a>
      </li>
    </ul>

    <!-- All Stock -->
    <div *ngIf="activeTab === 'all'" class="card">
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Product</th><th>Category</th><th>Quantity</th><th>Reorder Level</th><th>Status</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let s of stock" [class.table-warning]="s.quantity <= s.reorderLevel">
              <td>{{ s.productName }}</td>
              <td>{{ s.categoryName }}</td>
              <td>{{ s.quantity }}</td>
              <td>{{ s.reorderLevel }}</td>
              <td>
                <span class="badge" [class.bg-danger]="s.quantity <= s.reorderLevel" [class.bg-success]="s.quantity > s.reorderLevel">
                  {{ s.quantity <= s.reorderLevel ? 'Low Stock' : 'In Stock' }}
                </span>
              </td>
            </tr>
            <tr *ngIf="!stock.length"><td colspan="5" class="text-center text-muted py-3">No stock data</td></tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Low Stock -->
    <div *ngIf="activeTab === 'low'" class="card">
      <div class="card-header bg-danger text-white"><i class="bi bi-exclamation-triangle me-2"></i>Low Stock Items</div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Product</th><th>Current Qty</th><th>Reorder Level</th><th>Action Needed</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let s of lowStock">
              <td>{{ s.productName }}</td>
              <td><span class="text-danger fw-bold">{{ s.quantity }}</span></td>
              <td>{{ s.reorderLevel }}</td>
              <td>Reorder {{ s.reorderLevel - s.quantity }} units</td>
            </tr>
            <tr *ngIf="!lowStock.length"><td colspan="4" class="text-center text-muted py-3">No low stock items</td></tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Movements -->
    <div *ngIf="activeTab === 'movements'" class="card">
      <div class="card-header"><i class="bi bi-arrow-left-right me-2"></i>Stock Movements</div>
      <div class="card-body p-0">
        <table class="table table-hover mb-0">
          <thead class="table-light">
            <tr><th>Date</th><th>Product</th><th>Type</th><th>Quantity</th><th>Reference</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let m of movements">
              <td>{{ m.movementDate | date:'medium' }}</td>
              <td>{{ m.productName }}</td>
              <td>
                <span class="badge" [class.bg-success]="m.movementType === 'IN'" [class.bg-danger]="m.movementType === 'OUT'">
                  {{ m.movementType }}
                </span>
              </td>
              <td>{{ m.quantity }}</td>
              <td>{{ m.reference }}</td>
            </tr>
            <tr *ngIf="!movements.length"><td colspan="5" class="text-center text-muted py-3">No movements</td></tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class StockComponent implements OnInit {
  stock: any[] = [];
  lowStock: any[] = [];
  movements: any[] = [];
  activeTab = 'all';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.loadStock(); }

  loadStock(): void { this.api.getStock().subscribe(r => { if (r.success) this.stock = r.data; }); }
  loadLowStock(): void { this.api.getLowStock().subscribe(r => { if (r.success) this.lowStock = r.data; }); }
  loadMovements(): void { this.api.getStockMovements().subscribe(r => { if (r.success) this.movements = r.data; }); }
}

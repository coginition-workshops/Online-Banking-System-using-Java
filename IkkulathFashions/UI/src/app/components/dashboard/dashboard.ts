import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h4 class="mb-4"><i class="bi bi-speedometer2 me-2"></i>Dashboard</h4>

    <div class="row g-3 mb-4">
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-primary h-100">
          <div class="card-body text-center">
            <i class="bi bi-cart-check display-6"></i>
            <h6 class="mt-2">Total Sales</h6>
            <h4>{{ dashboard?.totalSales | currency:'INR' }}</h4>
          </div>
        </div>
      </div>
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-success h-100">
          <div class="card-body text-center">
            <i class="bi bi-bag display-6"></i>
            <h6 class="mt-2">Total Purchases</h6>
            <h4>{{ dashboard?.totalPurchases | currency:'INR' }}</h4>
          </div>
        </div>
      </div>
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-info h-100">
          <div class="card-body text-center">
            <i class="bi bi-box-seam display-6"></i>
            <h6 class="mt-2">Products</h6>
            <h4>{{ dashboard?.totalProducts }}</h4>
          </div>
        </div>
      </div>
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-warning h-100">
          <div class="card-body text-center">
            <i class="bi bi-exclamation-triangle display-6"></i>
            <h6 class="mt-2">Low Stock</h6>
            <h4>{{ dashboard?.lowStockCount }}</h4>
          </div>
        </div>
      </div>
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-secondary h-100">
          <div class="card-body text-center">
            <i class="bi bi-people display-6"></i>
            <h6 class="mt-2">Employees</h6>
            <h4>{{ dashboard?.totalEmployees }}</h4>
          </div>
        </div>
      </div>
      <div class="col-md-4 col-lg-2">
        <div class="card text-white bg-danger h-100">
          <div class="card-body text-center">
            <i class="bi bi-cash display-6"></i>
            <h6 class="mt-2">Salary Pending</h6>
            <h4>{{ dashboard?.totalSalaryPending | currency:'INR' }}</h4>
          </div>
        </div>
      </div>
    </div>

    <div class="row g-3">
      <div class="col-md-6">
        <div class="card">
          <div class="card-header"><i class="bi bi-cart-check me-2"></i>Recent Sales</div>
          <div class="card-body p-0">
            <table class="table table-sm table-hover mb-0">
              <thead class="table-light">
                <tr><th>Invoice</th><th>Customer</th><th>Amount</th><th>Date</th></tr>
              </thead>
              <tbody>
                <tr *ngFor="let s of dashboard?.recentSales">
                  <td>{{ s.invoiceNumber }}</td>
                  <td>{{ s.customerName }}</td>
                  <td>{{ s.totalAmount | currency:'INR' }}</td>
                  <td>{{ s.saleDate | date:'shortDate' }}</td>
                </tr>
                <tr *ngIf="!dashboard?.recentSales?.length">
                  <td colspan="4" class="text-center text-muted">No sales yet</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
      <div class="col-md-6">
        <div class="card">
          <div class="card-header"><i class="bi bi-bag me-2"></i>Recent Purchases</div>
          <div class="card-body p-0">
            <table class="table table-sm table-hover mb-0">
              <thead class="table-light">
                <tr><th>PO Number</th><th>Supplier</th><th>Amount</th><th>Date</th></tr>
              </thead>
              <tbody>
                <tr *ngFor="let p of dashboard?.recentPurchases">
                  <td>{{ p.purchaseNumber }}</td>
                  <td>{{ p.supplierName }}</td>
                  <td>{{ p.totalAmount | currency:'INR' }}</td>
                  <td>{{ p.purchaseDate | date:'shortDate' }}</td>
                </tr>
                <tr *ngIf="!dashboard?.recentPurchases?.length">
                  <td colspan="4" class="text-center text-muted">No purchases yet</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  `
})
export class DashboardComponent implements OnInit {
  dashboard: any = null;

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.apiService.getDashboard().subscribe({
      next: (res) => { if (res.success) this.dashboard = res.data; },
      error: () => {}
    });
  }
}

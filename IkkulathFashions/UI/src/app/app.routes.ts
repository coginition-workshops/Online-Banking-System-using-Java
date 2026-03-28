import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { LayoutComponent } from './components/layout/layout';
import { LoginComponent } from './components/login/login';
import { DashboardComponent } from './components/dashboard/dashboard';
import { SalesComponent } from './components/sales/sales';
import { SalesReturnComponent } from './components/sales-return/sales-return';
import { PurchaseComponent } from './components/purchase/purchase';
import { PurchaseReturnComponent } from './components/purchase-return/purchase-return';
import { StockComponent } from './components/stock/stock';
import { EmployeeSalaryComponent } from './components/employee-salary/employee-salary';
import { BillingComponent } from './components/billing/billing';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'sales', component: SalesComponent },
      { path: 'sales-return', component: SalesReturnComponent },
      { path: 'purchase', component: PurchaseComponent },
      { path: 'purchase-return', component: PurchaseReturnComponent },
      { path: 'stock', component: StockComponent },
      { path: 'employee-salary', component: EmployeeSalaryComponent },
      { path: 'billing', component: BillingComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];

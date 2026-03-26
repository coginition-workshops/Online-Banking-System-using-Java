import { Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { LayoutComponent } from './components/layout/layout.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { UserRegistrationComponent } from './components/user-registration/user-registration.component';
import { AddSalesComponent } from './components/sales/add-sales/add-sales.component';
import { ListSalesComponent } from './components/sales/list-sales/list-sales.component';
import { SalesReportComponent } from './components/sales/sales-report/sales-report.component';
import { PurchaseEntryComponent } from './components/purchase/purchase-entry/purchase-entry.component';
import { PurchaseListComponent } from './components/purchase/purchase-list/purchase-list.component';
import { PurchaseReportComponent } from './components/purchase/purchase-report/purchase-report.component';
import { authGuard, adminGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'user-registration', component: UserRegistrationComponent, canActivate: [adminGuard] },
      { path: 'sales/add', component: AddSalesComponent },
      { path: 'sales/list', component: ListSalesComponent },
      { path: 'sales/report', component: SalesReportComponent },
      { path: 'purchase/entry', component: PurchaseEntryComponent },
      { path: 'purchase/list', component: PurchaseListComponent },
      { path: 'purchase/report', component: PurchaseReportComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];

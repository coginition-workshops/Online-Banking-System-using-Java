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
import { AddSalesReturnComponent } from './components/sales-return/add-sales-return/add-sales-return.component';
import { SalesReturnListComponent } from './components/sales-return/sales-return-list/sales-return-list.component';
import { SalesReturnReportComponent } from './components/sales-return/sales-return-report/sales-return-report.component';
import { AddPurchaseReturnComponent } from './components/purchase-return/add-purchase-return/add-purchase-return.component';
import { PurchaseReturnListComponent } from './components/purchase-return/purchase-return-list/purchase-return-list.component';
import { PurchaseReturnReportComponent } from './components/purchase-return/purchase-return-report/purchase-return-report.component';
import { AddStockComponent } from './components/stock/add-stock/add-stock.component';
import { StockListComponent } from './components/stock/stock-list/stock-list.component';
import { StockReportComponent } from './components/stock/stock-report/stock-report.component';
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
      { path: 'sales-return/add', component: AddSalesReturnComponent },
      { path: 'sales-return/list', component: SalesReturnListComponent },
      { path: 'sales-return/report', component: SalesReturnReportComponent },
      { path: 'purchase/entry', component: PurchaseEntryComponent },
      { path: 'purchase/list', component: PurchaseListComponent },
      { path: 'purchase/report', component: PurchaseReportComponent },
      { path: 'purchase-return/add', component: AddPurchaseReturnComponent },
      { path: 'purchase-return/list', component: PurchaseReturnListComponent },
      { path: 'purchase-return/report', component: PurchaseReturnReportComponent },
      { path: 'stock/add', component: AddStockComponent },
      { path: 'stock/list', component: StockListComponent },
      { path: 'stock/report', component: StockReportComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];

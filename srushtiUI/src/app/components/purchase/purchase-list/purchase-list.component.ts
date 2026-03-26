import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PurchaseService } from '../../../services/purchase.service';
import { PurchaseData } from '../../../models/purchase.model';

@Component({
  selector: 'app-purchase-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './purchase-list.component.html',
  styleUrl: './purchase-list.component.scss'
})
export class PurchaseListComponent implements OnInit {
  purchaseData: PurchaseData[] = [];
  filteredPurchases: PurchaseData[] = [];
  searchTerm = '';
  selectedCategory = '';
  categories: string[] = [];

  constructor(
    private purchaseService: PurchaseService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.purchaseService.getPurchaseData().subscribe(data => {
      this.purchaseData = data;
      this.filteredPurchases = data;
      this.categories = [...new Set(data.map(p => p.category))];
      this.filterPurchases();
    });
  }

  filterPurchases(): void {
    this.filteredPurchases = this.purchaseData.filter(purchase => {
      const matchesSearch = !this.searchTerm ||
        purchase.productName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        purchase.supplierName.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesCategory = !this.selectedCategory || purchase.category === this.selectedCategory;
      return matchesSearch && matchesCategory;
    });
  }

  deletePurchase(id: number): void {
    if (confirm('Are you sure you want to delete this purchase entry?')) {
      this.purchaseService.deletePurchaseData(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddPurchase(): void {
    this.router.navigate(['/purchase/entry']);
  }

  getTotalAmount(): number {
    return this.filteredPurchases.reduce((sum, p) => sum + p.totalAmount, 0);
  }
}

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PurchaseReturnService } from '../../../services/purchase-return.service';
import { PurchaseReturnData } from '../../../models/purchase-return.model';

@Component({
  selector: 'app-purchase-return-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './purchase-return-list.component.html',
  styleUrl: './purchase-return-list.component.scss'
})
export class PurchaseReturnListComponent implements OnInit {
  returnData: PurchaseReturnData[] = [];
  filteredReturns: PurchaseReturnData[] = [];
  searchTerm = '';
  selectedCategory = '';
  categories: string[] = [];

  constructor(
    private purchaseReturnService: PurchaseReturnService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.purchaseReturnService.getReturnData().subscribe(data => {
      this.returnData = data;
      this.filteredReturns = data;
      this.categories = [...new Set(data.map(r => r.category))];
      this.filterReturns();
    });
  }

  filterReturns(): void {
    this.filteredReturns = this.returnData.filter(item => {
      const matchesSearch = !this.searchTerm ||
        item.productName.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        item.supplierName.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesCategory = !this.selectedCategory || item.category === this.selectedCategory;
      return matchesSearch && matchesCategory;
    });
  }

  deleteReturn(id: number): void {
    if (confirm('Are you sure you want to delete this purchase return entry?')) {
      this.purchaseReturnService.deleteReturnData(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddReturn(): void {
    this.router.navigate(['/purchase-return/add']);
  }

  getTotalAmount(): number {
    return this.filteredReturns.reduce((sum, r) => sum + r.totalAmount, 0);
  }
}

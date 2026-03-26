import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { SalesReturnService } from '../../../services/sales-return.service';
import { SalesReturnData } from '../../../models/sales-return.model';

@Component({
  selector: 'app-sales-return-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sales-return-list.component.html',
  styleUrl: './sales-return-list.component.scss'
})
export class SalesReturnListComponent implements OnInit {
  returnData: SalesReturnData[] = [];
  filteredReturns: SalesReturnData[] = [];
  searchTerm = '';
  selectedCategory = '';
  categories: string[] = [];

  constructor(
    private salesReturnService: SalesReturnService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.salesReturnService.getReturnData().subscribe(data => {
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
        item.customerName.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesCategory = !this.selectedCategory || item.category === this.selectedCategory;
      return matchesSearch && matchesCategory;
    });
  }

  deleteReturn(id: number): void {
    if (confirm('Are you sure you want to delete this sales return entry?')) {
      this.salesReturnService.deleteReturnData(id).subscribe(() => {
        this.loadData();
      });
    }
  }

  goToAddReturn(): void {
    this.router.navigate(['/sales-return/add']);
  }

  getTotalAmount(): number {
    return this.filteredReturns.reduce((sum, r) => sum + r.totalAmount, 0);
  }
}

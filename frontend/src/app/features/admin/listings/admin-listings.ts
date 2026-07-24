import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { AdminService } from '../../../core/services/admin.service';
import { VehicleCategoryFilter } from '../../../core/models/admin-report.model';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-admin-listings',
  standalone: true,
  imports: [
    DatePipe,
    TitleCasePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    CurrencyGbpPipe,
    LoadingSpinnerComponent,
  ],
  templateUrl: './admin-listings.html',
  styleUrl: './admin-listings.scss',
})
export class AdminListingsComponent implements OnInit {
  readonly admin = inject(AdminService);

  readonly category = signal<VehicleCategoryFilter>('');
  readonly page = signal(0);
  readonly pageSize = signal(10);
  readonly jumpPage = new FormControl(1, {
    nonNullable: true,
    validators: [Validators.min(1)],
  });

  readonly report = this.admin.salesReport;

  ngOnInit(): void {
    this.reload();
  }

  setCategory(value: VehicleCategoryFilter): void {
    this.category.set(value);
    this.page.set(0);
    this.jumpPage.setValue(1);
    this.reload();
  }

  setPageSize(size: number): void {
    this.pageSize.set(size);
    this.page.set(0);
    this.jumpPage.setValue(1);
    this.reload();
  }

  prevPage(): void {
    if (this.page() <= 0) return;
    this.page.update((p) => p - 1);
    this.jumpPage.setValue(this.page() + 1);
    this.reload();
  }

  nextPage(): void {
    const total = this.report()?.totalPages ?? 1;
    if (this.page() >= total - 1) return;
    this.page.update((p) => p + 1);
    this.jumpPage.setValue(this.page() + 1);
    this.reload();
  }

  jumpToPage(): void {
    const total = this.report()?.totalPages ?? 1;
    let target = Math.floor(this.jumpPage.value || 1);
    target = Math.min(Math.max(target, 1), total);
    this.jumpPage.setValue(target);
    this.page.set(target - 1);
    this.reload();
  }

  private reload(): void {
    this.admin.loadSalesReport(this.category(), this.page(), this.pageSize());
  }
}

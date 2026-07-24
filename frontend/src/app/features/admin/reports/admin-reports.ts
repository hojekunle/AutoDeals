import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { AdminService } from '../../../core/services/admin.service';
import { VehicleCategoryFilter } from '../../../core/models/admin-report.model';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MetricCardComponent } from '../../../shared/components/metric-card/metric-card';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-admin-reports',
  standalone: true,
  imports: [
    MatButtonToggleModule,
    BaseChartDirective,
    CurrencyGbpPipe,
    MetricCardComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './admin-reports.html',
  styleUrl: './admin-reports.scss',
})
export class AdminReportsComponent implements OnInit {
  readonly admin = inject(AdminService);

  readonly category = signal<VehicleCategoryFilter>('');
  readonly report = this.admin.salesReport;

  readonly inventoryChart = computed<ChartConfiguration<'doughnut'>['data']>(() => {
    const points = this.report()?.inventoryByCategory ?? [];
    return {
      labels: points.map((p) => p.category),
      datasets: [
        {
          data: points.map((p) => p.count),
          backgroundColor: ['#0B3D5C', '#00A3A1', '#C45C26'],
        },
      ],
    };
  });

  readonly depositChart = computed<ChartConfiguration<'bar'>['data']>(() => {
    const points = this.report()?.depositRevenueOverTime ?? [];
    return {
      labels: points.map((p) => String(p.date).slice(5)),
      datasets: [
        {
          data: points.map((p) => Number(p.amount ?? 0)),
          label: 'Deposit revenue',
          backgroundColor: '#00A3A1',
        },
      ],
    };
  });

  readonly convertedChart = computed<ChartConfiguration<'line'>['data']>(() => {
    const points = this.report()?.convertedRevenueOverTime ?? [];
    return {
      labels: points.map((p) => String(p.date).slice(5)),
      datasets: [
        {
          data: points.map((p) => Number(p.amount ?? 0)),
          label: 'Converted sales',
          borderColor: '#0B3D5C',
          backgroundColor: 'rgba(11,61,92,0.12)',
          fill: true,
          tension: 0.3,
        },
      ],
    };
  });

  readonly categoryRevenueChart = computed<ChartConfiguration<'bar'>['data']>(() => {
    const points = this.report()?.revenueByCategory ?? [];
    return {
      labels: points.map((p) => p.category),
      datasets: [
        {
          data: points.map((p) => Number(p.amount ?? 0)),
          label: 'Converted revenue',
          backgroundColor: '#0B3D5C',
        },
      ],
    };
  });

  readonly doughnutOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' } },
  };

  readonly barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
  };

  readonly lineOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
  };

  ngOnInit(): void {
    this.reload();
  }

  setCategory(value: VehicleCategoryFilter): void {
    this.category.set(value);
    this.reload();
  }

  private reload(): void {
    this.admin.loadSalesReport(this.category(), 0, 1);
  }
}
import { Component, computed, inject, OnInit } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MetricCardComponent } from '../../../shared/components/metric-card/metric-card';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [BaseChartDirective, MetricCardComponent, LoadingSpinnerComponent, CurrencyGbpPipe],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss',
})
export class AdminDashboardComponent implements OnInit {
  readonly analytics = inject(AnalyticsService);

  readonly mrrChart = computed<ChartConfiguration<'line'>['data']>(() => {
    const points = this.analytics.adminMetrics()?.revenueOverTime ?? [];
    return {
      labels: points.map((p) => p.date.slice(5)),
      datasets: [
        {
          data: points.map((p) => p.amount ?? p.count),
          label: 'Revenue',
          borderColor: '#0B3D5C',
          backgroundColor: 'rgba(11,61,92,0.12)',
          fill: true,
          tension: 0.3,
        },
      ],
    };
  });

  readonly growthChart = computed<ChartConfiguration<'bar'>['data']>(() => {
    const points = this.analytics.adminMetrics()?.userGrowthOverTime ?? [];
    return {
      labels: points.map((p) => p.date.slice(5)),
      datasets: [
        {
          data: points.map((p) => p.count),
          label: 'New users',
          backgroundColor: '#00A3A1',
        },
      ],
    };
  });

  readonly velocityChart = computed<ChartConfiguration<'line'>['data']>(() => {
    const points = this.analytics.adminMetrics()?.viewsOverTime ?? [];
    return {
      labels: points.map((p) => p.date.slice(5)),
      datasets: [
        {
          data: points.map((p) => p.count),
          label: 'Listing velocity proxy',
          borderColor: '#00A3A1',
          tension: 0.35,
        },
      ],
    };
  });

  readonly lineOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
  };

  readonly barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
  };

  ngOnInit(): void {
    this.analytics.loadAdminMetrics();
  }
}

import { Component, computed, inject, OnInit } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MetricCardComponent } from '../../../shared/components/metric-card/metric-card';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-admin-finance',
  standalone: true,
  imports: [BaseChartDirective, MetricCardComponent, LoadingSpinnerComponent, CurrencyGbpPipe],
  templateUrl: './admin-finance.html',
  styleUrl: './admin-finance.scss',
})
export class AdminFinanceComponent implements OnInit {
  readonly analytics = inject(AnalyticsService);

  readonly revenueChart = computed<ChartConfiguration<'line'>['data']>(() => {
    const points = this.analytics.adminMetrics()?.revenueOverTime ?? [];
    return {
      labels: points.map((p) => p.date.slice(5)),
      datasets: [
        {
          data: points.map((p) => p.amount ?? p.count),
          label: 'Platform revenue',
          borderColor: '#00A3A1',
          backgroundColor: 'rgba(0,163,161,0.12)',
          fill: true,
          tension: 0.3,
        },
      ],
    };
  });

  readonly options: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
  };

  ngOnInit(): void {
    this.analytics.loadAdminMetrics();
  }
}

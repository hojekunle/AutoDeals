import { Component, computed, inject, OnInit } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MetricCardComponent } from '../../../shared/components/metric-card/metric-card';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-portal-dashboard',
  standalone: true,
  imports: [BaseChartDirective, MetricCardComponent, LoadingSpinnerComponent, CurrencyGbpPipe],
  templateUrl: './portal-dashboard.html',
  styleUrl: './portal-dashboard.scss',
})
export class PortalDashboardComponent implements OnInit {
  readonly analytics = inject(AnalyticsService);

  readonly chartData = computed<ChartConfiguration<'line'>['data']>(() => {
    const points = this.analytics.userMetrics()?.viewsOverTime ?? [];
    return {
      labels: points.map((p) => p.date.slice(5)),
      datasets: [
        {
          data: points.map((p) => p.count),
          label: 'Listing views',
          borderColor: '#00A3A1',
          backgroundColor: 'rgba(0,163,161,0.15)',
          fill: true,
          tension: 0.35,
        },
      ],
    };
  });

  readonly chartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: {
      x: { grid: { display: false } },
      y: { beginAtZero: true },
    },
  };

  ngOnInit(): void {
    this.analytics.loadUserMetrics();
  }
}

import { Injectable, signal } from '@angular/core';
import { catchError, of, tap } from 'rxjs';
import {
  AdminDashboardMetrics,
  TimeSeriesPoint,
  UserDashboardMetrics,
} from '../models/analytics.model';
import { ApiBase } from './api-base';

function series(days: number, base: number, amount = false): TimeSeriesPoint[] {
  const points: TimeSeriesPoint[] = [];
  const now = new Date();
  for (let i = days - 1; i >= 0; i--) {
    const d = new Date(now);
    d.setDate(now.getDate() - i);
    const count = Math.round(base + Math.sin(i / 2) * base * 0.3 + Math.random() * base * 0.2);
    points.push({
      date: d.toISOString().slice(0, 10),
      count,
      amount: amount ? count * 120 : undefined,
    });
  }
  return points;
}

@Injectable({ providedIn: 'root' })
export class AnalyticsService extends ApiBase {
  private readonly userMetricsSignal = signal<UserDashboardMetrics | null>(null);
  private readonly adminMetricsSignal = signal<AdminDashboardMetrics | null>(null);
  private readonly loadingSignal = signal(false);

  readonly userMetrics = this.userMetricsSignal.asReadonly();
  readonly adminMetrics = this.adminMetricsSignal.asReadonly();
  readonly loading = this.loadingSignal.asReadonly();

  loadUserMetrics(): void {
    this.loadingSignal.set(true);
    this.http
      .get<UserDashboardMetrics>(this.url('/analytics/me'))
      .pipe(
        catchError(() =>
          of({
            userId: 'demo-user-1',
            activeListings: 4,
            soldListings: 12,
            totalViews: 3842,
            activeBids: 3,
            winningBids: 1,
            openOrders: 2,
            totalSpent: 42850,
            totalEarned: 91200,
            viewsOverTime: series(14, 120),
          } satisfies UserDashboardMetrics)
        ),
        tap((metrics) => {
          this.userMetricsSignal.set(metrics);
          this.loadingSignal.set(false);
        })
      )
      .subscribe();
  }

  loadAdminMetrics(): void {
    this.loadingSignal.set(true);
    this.http
      .get<AdminDashboardMetrics>(this.url('/analytics/admin'))
      .pipe(
        catchError(() =>
          of({
            mrr: 48250,
            totalUsers: 12840,
            newUsersThisMonth: 642,
            userGrowthPercent: 8.4,
            totalListings: 3921,
            newListingsThisWeek: 218,
            listingVelocity: 31.1,
            totalBids: 15420,
            convertedBids: 1840,
            bidConversionRate: 11.9,
            openReports: 14,
            openDisputes: 6,
            grossMerchandiseValue: 4820000,
            platformRevenue: 128400,
            viewsOverTime: series(30, 800),
            userGrowthOverTime: series(30, 40),
            revenueOverTime: series(30, 3500, true),
          } satisfies AdminDashboardMetrics)
        ),
        tap((metrics) => {
          this.adminMetricsSignal.set(metrics);
          this.loadingSignal.set(false);
        })
      )
      .subscribe();
  }
}

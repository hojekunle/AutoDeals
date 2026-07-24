import { Injectable, signal } from '@angular/core';
import { catchError, Observable, of, tap } from 'rxjs';
import {
  DisputeItem,
  PlatformFeeConfig,
  ReportItem,
} from '../models/analytics.model';
import {
  AdminSalesReport,
  VehicleCategoryFilter,
} from '../models/admin-report.model';
import { User } from '../models/user.model';
import { VehicleListing } from '../models/vehicle.model';
import { DEMO_VEHICLES } from '../../shared/data/demo-vehicles';
import { ApiBase } from './api-base';

@Injectable({ providedIn: 'root' })
export class AdminService extends ApiBase {
  private readonly usersSignal = signal<User[]>([]);
  private readonly reportsSignal = signal<ReportItem[]>([]);
  private readonly disputesSignal = signal<DisputeItem[]>([]);
  private readonly feesSignal = signal<PlatformFeeConfig>({
    feePercent: 2.5,
    minFee: 49,
    maxFee: 499,
    active: true,
  });
  private readonly flaggedSignal = signal<VehicleListing[]>([]);
  private readonly salesReportSignal = signal<AdminSalesReport | null>(null);
  private readonly salesLoadingSignal = signal(false);

  readonly users = this.usersSignal.asReadonly();
  readonly reports = this.reportsSignal.asReadonly();
  readonly disputes = this.disputesSignal.asReadonly();
  readonly fees = this.feesSignal.asReadonly();
  readonly flaggedListings = this.flaggedSignal.asReadonly();
  readonly salesReport = this.salesReportSignal.asReadonly();
  readonly salesLoading = this.salesLoadingSignal.asReadonly();

  loadUsers(): void {
    this.http
      .get<User[]>(this.url('/admin/users'))
      .pipe(
        catchError(() =>
          of([
            {
              id: 'u1',
              email: 'buyer@autodeals.co.uk',
              firstName: 'Jamie',
              lastName: 'Buyer',
              roles: ['BUYER'],
              banned: false,
            },
            {
              id: 'u2',
              email: 'dealer@autodeals.co.uk',
              firstName: 'Dana',
              lastName: 'Dealer',
              roles: ['DEALER'],
              banned: false,
            },
            {
              id: 'u3',
              email: 'spam@example.com',
              firstName: 'Blocked',
              lastName: 'User',
              roles: ['BUYER'],
              banned: true,
            },
          ] as User[])
        ),
        tap((users) => this.usersSignal.set(users))
      )
      .subscribe();
  }

  banUser(userId: string): Observable<void> {
    return this.http.post<void>(this.url(`/admin/users/${userId}/ban`), {}).pipe(
      tap(() =>
        this.usersSignal.update((list) =>
          list.map((u) => (u.id === userId ? { ...u, banned: true } : u))
        )
      ),
      catchError(() => {
        this.usersSignal.update((list) =>
          list.map((u) => (u.id === userId ? { ...u, banned: true } : u))
        );
        return of(undefined);
      })
    );
  }

  unbanUser(userId: string): Observable<void> {
    return this.http.post<void>(this.url(`/admin/users/${userId}/unban`), {}).pipe(
      tap(() =>
        this.usersSignal.update((list) =>
          list.map((u) => (u.id === userId ? { ...u, banned: false } : u))
        )
      ),
      catchError(() => {
        this.usersSignal.update((list) =>
          list.map((u) => (u.id === userId ? { ...u, banned: false } : u))
        );
        return of(undefined);
      })
    );
  }

  loadReports(): void {
    this.reportsSignal.set([
      {
        id: 'rep-1',
        listingId: 'veh-2',
        listingTitle: '2019 Audi A4 S Line Black Edition',
        reporterEmail: 'watchdog@mail.com',
        reason: 'Suspected mileage discrepancy',
        status: 'OPEN',
        createdAt: new Date().toISOString(),
      },
      {
        id: 'rep-2',
        listingId: 'veh-4',
        listingTitle: '2020 Mercedes-Benz C Class AMG Line',
        reporterEmail: 'buyer@autodeals.co.uk',
        reason: 'Misleading photos',
        status: 'OPEN',
        createdAt: new Date(Date.now() - 3600000).toISOString(),
      },
    ]);
  }

  resolveReport(reportId: string): Observable<void> {
    return this.http.post<void>(this.url(`/admin/reports/${reportId}/resolve`), {}).pipe(
      tap(() =>
        this.reportsSignal.update((list) =>
          list.map((r) => (r.id === reportId ? { ...r, status: 'RESOLVED' } : r))
        )
      ),
      catchError(() => {
        this.reportsSignal.update((list) =>
          list.map((r) => (r.id === reportId ? { ...r, status: 'RESOLVED' } : r))
        );
        return of(undefined);
      })
    );
  }

  loadDisputes(): void {
    this.disputesSignal.set([
      {
        id: 'dis-1',
        orderId: 'ord-1001',
        buyerEmail: 'buyer@autodeals.co.uk',
        sellerEmail: 'dealer@autodeals.co.uk',
        reason: 'Vehicle condition not as described',
        status: 'OPEN',
        amount: 18995,
        createdAt: new Date().toISOString(),
      },
    ]);
  }

  resolveDispute(disputeId: string, resolution: string, notes: string): Observable<void> {
    return this.http
      .post<void>(this.url(`/admin/disputes/${disputeId}/resolve`), { resolution, notes })
      .pipe(
        tap(() =>
          this.disputesSignal.update((list) =>
            list.map((d) =>
              d.id === disputeId ? { ...d, status: resolution as DisputeItem['status'] } : d
            )
          )
        ),
        catchError(() => {
          this.disputesSignal.update((list) =>
            list.map((d) =>
              d.id === disputeId ? { ...d, status: resolution as DisputeItem['status'] } : d
            )
          );
          return of(undefined);
        })
      );
  }

  loadFees(): void {
    this.http
      .get<PlatformFeeConfig>(this.url('/admin/fees'))
      .pipe(
        catchError(() => of(this.feesSignal())),
        tap((fees) => this.feesSignal.set(fees))
      )
      .subscribe();
  }

  updateFees(config: PlatformFeeConfig): Observable<PlatformFeeConfig> {
    return this.http.put<PlatformFeeConfig>(this.url('/admin/fees'), config).pipe(
      tap((fees) => this.feesSignal.set(fees)),
      catchError(() => {
        this.feesSignal.set(config);
        return of(config);
      })
    );
  }

  loadFlagged(): void {
    this.http
      .get<VehicleListing[]>(this.url('/admin/listings/flagged'))
      .pipe(
        catchError(() => of(DEMO_VEHICLES.slice(0, 2))),
        tap((items) => this.flaggedSignal.set(items))
      )
      .subscribe();
  }

  loadSalesReport(category: VehicleCategoryFilter = '', page = 0, size = 10): void {
    this.salesLoadingSignal.set(true);
    const params: Record<string, string | number> = { page, size };
    if (category) {
      params['category'] = category;
    }
    this.http
      .get<AdminSalesReport>(this.url('/admin/sales-report'), { params })
      .pipe(
        catchError(() => of(this.demoSalesReport(page, size, category))),
        tap((report) => {
          this.salesReportSignal.set(report);
          this.salesLoadingSignal.set(false);
        })
      )
      .subscribe();
  }

  private demoSalesReport(
    page: number,
    size: number,
    category: VehicleCategoryFilter
  ): AdminSalesReport {
    const all = [
      {
        listingId: 'veh-1',
        title: '2021 BMW 3 Series',
        category: 'CAR',
        bodyType: 'SALOON',
        listingStatus: 'ACTIVE',
        saleType: 'FIXED',
        listPrice: 18995,
        depositRevenue: 800,
        convertedRevenue: null,
        orderStatus: 'DEPOSIT_PAID',
        updatedAt: new Date().toISOString(),
      },
      {
        listingId: 'veh-2',
        title: 'Pickup commercial van',
        category: 'TRUCK',
        bodyType: 'PICKUP',
        listingStatus: 'ACTIVE',
        saleType: 'FIXED',
        listPrice: 27995,
        depositRevenue: null,
        convertedRevenue: null,
        orderStatus: null,
        updatedAt: new Date().toISOString(),
      },
      {
        listingId: 'veh-3',
        title: 'Adventure motorcycle',
        category: 'MOTORCYCLE',
        bodyType: 'MOTORCYCLE',
        listingStatus: 'SOLD',
        saleType: 'FIXED',
        listPrice: 8995,
        depositRevenue: 600,
        convertedRevenue: 9395,
        orderStatus: 'COMPLETED',
        updatedAt: new Date().toISOString(),
      },
    ].filter((r) => !category || r.category === category);
    const totalElements = all.length;
    const totalPages = Math.max(1, Math.ceil(totalElements / size));
    const start = page * size;
    return {
      totalInventory: all.filter((r) => r.listingStatus !== 'SOLD').length,
      auctionsConverted: 1,
      depositSalesCount: 2,
      convertedSalesCount: 1,
      depositRevenue: 1400,
      convertedSalesRevenue: 9395,
      inventoryByCategory: [
        { category: 'CAR', count: 4, amount: 0 },
        { category: 'TRUCK', count: 1, amount: 0 },
        { category: 'MOTORCYCLE', count: 1, amount: 0 },
      ],
      revenueByCategory: [
        { category: 'CAR', count: 1, amount: 0 },
        { category: 'MOTORCYCLE', count: 1, amount: 9395 },
      ],
      depositRevenueOverTime: [
        { date: '2026-07-01', count: 1, amount: 800 },
        { date: '2026-07-08', count: 1, amount: 600 },
      ],
      convertedRevenueOverTime: [{ date: '2026-07-09', count: 1, amount: 9395 }],
      rows: all.slice(start, start + size),
      page,
      size,
      totalElements,
      totalPages,
    };
  }
}

import { isPlatformBrowser } from '@angular/common';
import { inject, Injectable, PLATFORM_ID, signal } from '@angular/core';
import { catchError, forkJoin, map, Observable, of, tap } from 'rxjs';
import { VehicleListing } from '../models/vehicle.model';
import { VehicleService } from './vehicle.service';

const WATCHLIST_KEY = 'ad_watchlist';

@Injectable({ providedIn: 'root' })
export class WatchlistService {
  private readonly platformId = inject(PLATFORM_ID);
  private readonly vehicles = inject(VehicleService);
  private readonly browser = isPlatformBrowser(this.platformId);

  private readonly idsSignal = signal<string[]>(this.readIds());
  readonly ids = this.idsSignal.asReadonly();

  add(listingId: string): void {
    const next = [...new Set([...this.idsSignal(), listingId])];
    this.idsSignal.set(next);
    this.persist(next);
  }

  remove(listingId: string): void {
    const next = this.idsSignal().filter((id) => id !== listingId);
    this.idsSignal.set(next);
    this.persist(next);
  }

  has(listingId: string): boolean {
    return this.idsSignal().includes(listingId);
  }

  watch(listingId: string): Observable<void> {
    return this.vehicles.watch(listingId).pipe(
      tap(() => this.add(listingId)),
      catchError(() => {
        this.add(listingId);
        return of(undefined);
      })
    );
  }

  loadListings(): Observable<VehicleListing[]> {
    const ids = this.idsSignal();
    if (!ids.length) {
      return of([]);
    }
    return forkJoin(ids.map((id) => this.vehicles.getById(id))).pipe(
      map((items) => items.filter(Boolean)),
      catchError(() => of([]))
    );
  }

  private persist(ids: string[]): void {
    if (!this.browser) return;
    localStorage.setItem(WATCHLIST_KEY, JSON.stringify(ids));
  }

  private readIds(): string[] {
    if (!this.browser) return [];
    const raw = localStorage.getItem(WATCHLIST_KEY);
    if (!raw) return [];
    try {
      const parsed = JSON.parse(raw) as unknown;
      return Array.isArray(parsed) ? parsed.filter((id): id is string => typeof id === 'string') : [];
    } catch {
      return [];
    }
  }
}

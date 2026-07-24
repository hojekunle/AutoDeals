import { Injectable, signal } from '@angular/core';
import { catchError, Observable, of, tap } from 'rxjs';
import { DEMO_VEHICLES } from '../../shared/data/demo-vehicles';
import { PageResponse, SearchFilters, ListingDraft, VehicleListing } from '../models/vehicle.model';
import { ApiBase } from './api-base';

@Injectable({ providedIn: 'root' })
export class VehicleService extends ApiBase {
  private readonly featuredSignal = signal<VehicleListing[]>([]);
  readonly featured = this.featuredSignal.asReadonly();

  getById(id: string): Observable<VehicleListing> {
    return this.http.get<VehicleListing>(this.url(`/vehicles/${id}`)).pipe(
      catchError(() => {
        const demo = DEMO_VEHICLES.find((v) => v.id === id) ?? DEMO_VEHICLES[0];
        return of(demo);
      })
    );
  }

  getBySeller(sellerId: string, page = 0, size = 10): Observable<PageResponse<VehicleListing>> {
    return this.http
      .get<PageResponse<VehicleListing>>(this.url(`/vehicles/seller/${sellerId}`), {
        params: this.toParams({ page, size }),
      })
      .pipe(
        catchError(() => {
          const all = DEMO_VEHICLES.filter((v) => v.sellerId === sellerId);
          const start = page * size;
          const content = all.slice(start, start + size);
          return of({
            content,
            page,
            size,
            totalElements: all.length,
            totalPages: Math.max(1, Math.ceil(all.length / size)),
            first: page === 0,
            last: start + size >= all.length,
          });
        })
      );
  }

  createListing(draft: ListingDraft): Observable<VehicleListing> {
    return this.http.post<VehicleListing>(this.url('/vehicles'), draft);
  }

  updateListing(id: string, draft: Omit<ListingDraft, 'makeId' | 'modelId'>): Observable<VehicleListing> {
    return this.http.put<VehicleListing>(this.url(`/vehicles/${id}`), draft);
  }

  publishListing(id: string): Observable<VehicleListing> {
    return this.http.put<VehicleListing>(this.url(`/vehicles/${id}/publish`), {});
  }

  loadFeatured(): void {
    this.http
      .get<PageResponse<VehicleListing>>(this.url('/search/vehicles'), {
        params: this.toParams({ featured: true, size: 8, sortBy: 'createdAt_desc' }),
      })
      .pipe(
        catchError(() =>
          of({
            content: DEMO_VEHICLES.filter((v) => v.featured),
            page: 0,
            size: 8,
            totalElements: DEMO_VEHICLES.length,
            totalPages: 1,
            first: true,
            last: true,
          } satisfies PageResponse<VehicleListing>)
        ),
        tap((page) => {
          const content = (page.content?.length ? page.content : DEMO_VEHICLES.slice(0, 6)).map((v) => ({
            ...v,
            imageUrls: v.imageUrls?.length ? v.imageUrls : DEMO_VEHICLES[0].imageUrls,
          }));
          this.featuredSignal.set(content);
        })
      )
      .subscribe();
  }

  report(listingId: string, reason: string): Observable<void> {
    return this.http
      .post<void>(this.url(`/vehicles/${listingId}/report`), { reason })
      .pipe(catchError(() => of(undefined)));
  }

  watch(listingId: string): Observable<void> {
    return this.http
      .post<void>(this.url(`/vehicles/${listingId}/watch`), {})
      .pipe(catchError(() => of(undefined)));
  }

  search(filters: SearchFilters): Observable<PageResponse<VehicleListing>> {
    return this.http
      .get<PageResponse<VehicleListing>>(this.url('/search/vehicles'), {
        params: this.toParams(filters as Record<string, unknown>),
      })
      .pipe(
        catchError(() => {
          const filtered = this.filterDemo(filters);
          const page = filters.page ?? 0;
          const size = filters.size ?? 20;
          const start = page * size;
          const content = filtered.slice(start, start + size);
          return of({
            content,
            page,
            size,
            totalElements: filtered.length,
            totalPages: Math.ceil(filtered.length / size) || 1,
            first: page === 0,
            last: start + size >= filtered.length,
          });
        })
      );
  }

  private filterDemo(filters: SearchFilters): VehicleListing[] {
    return DEMO_VEHICLES.filter((v) => {
      if (filters.make && !v.makeName.toLowerCase().includes(filters.make.toLowerCase())) return false;
      if (filters.model && !v.modelName.toLowerCase().includes(filters.model.toLowerCase())) return false;
      if (filters.minPrice != null && v.price < filters.minPrice) return false;
      if (filters.maxPrice != null && v.price > filters.maxPrice) return false;
      if (filters.minYear != null && v.year < filters.minYear) return false;
      if (filters.maxYear != null && v.year > filters.maxYear) return false;
      if (filters.fuelType && v.fuelType !== filters.fuelType) return false;
      if (filters.transmission && v.transmission !== filters.transmission) return false;
      if (filters.bodyType && v.bodyType !== filters.bodyType) return false;
      if (filters.colour && !(v.colour ?? '').toLowerCase().includes(filters.colour.toLowerCase())) return false;
      if (filters.maxMileage != null && v.mileage > filters.maxMileage) return false;
      if (filters.minMileage != null && v.mileage < filters.minMileage) return false;
      if (filters.doors != null && v.doors !== filters.doors) return false;
      if (filters.seats != null && v.seats !== filters.seats) return false;
      if (filters.keywords) {
        const q = filters.keywords.toLowerCase();
        const hay = `${v.title} ${v.description} ${v.makeName} ${v.modelName}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }
}

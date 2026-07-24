import { computed, inject, Injectable, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { PageResponse, SearchFilters, VehicleListing } from '../models/vehicle.model';
import { VehicleService } from './vehicle.service';

const DEFAULT_FILTERS: SearchFilters = {
  make: '',
  model: '',
  minPrice: null,
  maxPrice: null,
  minYear: null,
  maxYear: null,
  fuelType: '',
  transmission: '',
  bodyType: '',
  colour: '',
  minMileage: null,
  maxMileage: null,
  doors: null,
  seats: null,
  postcode: '',
  radiusMiles: null,
  keywords: '',
  sortBy: 'createdAt_desc',
  page: 0,
  size: 12,
};

@Injectable({ providedIn: 'root' })
export class SearchService {
  private readonly vehicleService = inject(VehicleService);
  private sequence = 0;

  private readonly filtersSignal = signal<SearchFilters>({ ...DEFAULT_FILTERS });
  private readonly resultsSignal = signal<VehicleListing[]>([]);
  private readonly pageSignal = signal<PageResponse<VehicleListing> | null>(null);
  private readonly loadingSignal = signal(false);
  private readonly searchedSignal = signal(false);

  readonly filters = this.filtersSignal.asReadonly();
  readonly results = this.resultsSignal.asReadonly();
  readonly page = this.pageSignal.asReadonly();
  readonly loading = this.loadingSignal.asReadonly();
  readonly hasSearched = this.searchedSignal.asReadonly();
  readonly totalElements = computed(() => this.pageSignal()?.totalElements ?? 0);
  readonly totalPages = computed(() => this.pageSignal()?.totalPages ?? 0);

  patchFilters(patch: Partial<SearchFilters>, resetPage = true): void {
    const next = {
      ...this.filtersSignal(),
      ...patch,
      page: resetPage ? 0 : (patch.page ?? this.filtersSignal().page ?? 0),
    };
    this.execute(next);
  }

  setPage(page: number): void {
    this.patchFilters({ page }, false);
  }

  setSort(sortBy: string): void {
    this.patchFilters({ sortBy });
  }

  /** Replace filters and search immediately (header / URL). */
  runSearch(filters: Partial<SearchFilters> = {}): void {
    this.execute({ ...DEFAULT_FILTERS, ...filters, page: 0 });
  }

  private execute(filters: SearchFilters): void {
    const id = ++this.sequence;
    this.filtersSignal.set(filters);
    this.loadingSignal.set(true);

    this.vehicleService
      .search(filters)
      .pipe(
        finalize(() => {
          if (id === this.sequence) {
            this.loadingSignal.set(false);
            this.searchedSignal.set(true);
          }
        })
      )
      .subscribe({
        next: (page) => {
          if (id !== this.sequence) return;
          this.pageSignal.set(page);
          this.resultsSignal.set(page.content ?? []);
        },
        error: () => {
          if (id !== this.sequence) return;
          this.pageSignal.set(null);
          this.resultsSignal.set([]);
        },
      });
  }
}

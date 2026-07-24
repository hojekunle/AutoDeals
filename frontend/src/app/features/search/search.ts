import { TitleCasePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { debounceTime, distinctUntilChanged, map, skip } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { CatalogService } from '../../core/services/catalog.service';
import { SearchService } from '../../core/services/search.service';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner';
import { VehicleCardComponent } from '../../shared/components/vehicle-card/vehicle-card';

@Component({
  selector: 'app-search',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    TitleCasePipe,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatPaginatorModule,
    VehicleCardComponent,
    LoadingSpinnerComponent,
    EmptyStateComponent,
  ],
  templateUrl: './search.html',
  styleUrl: './search.scss',
})
export class SearchComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  readonly search = inject(SearchService);
  readonly catalog = inject(CatalogService);

  readonly fuels = ['PETROL', 'DIESEL', 'HYBRID', 'ELECTRIC', 'PLUGIN_HYBRID'];
  readonly transmissions = ['MANUAL', 'AUTOMATIC', 'SEMI_AUTOMATIC', 'CVT'];
  readonly bodies = ['HATCHBACK', 'SALOON', 'ESTATE', 'SUV', 'COUPE', 'CONVERTIBLE', 'MPV'];
  readonly colours = ['Black', 'White', 'Silver', 'Grey', 'Blue', 'Red'];
  readonly sortOptions = [
    { value: 'createdAt_desc', label: 'Newest listed' },
    { value: 'price_asc', label: 'Price: low to high' },
    { value: 'price_desc', label: 'Price: high to low' },
    { value: 'mileage_asc', label: 'Mileage: low to high' },
    { value: 'year_desc', label: 'Year: newest' },
  ];

  readonly form = this.fb.nonNullable.group({
    make: '',
    model: '',
    minPrice: null as number | null,
    maxPrice: null as number | null,
    minYear: null as number | null,
    maxYear: null as number | null,
    fuelType: '',
    transmission: '',
    bodyType: '',
    colour: '',
    minMileage: null as number | null,
    maxMileage: null as number | null,
    doors: null as number | null,
    seats: null as number | null,
    postcode: '',
    radiusMiles: null as number | null,
    keywords: '',
    sortBy: 'createdAt_desc',
  });

  ngOnInit(): void {
    this.catalog.loadMakes();

    const initialQ = this.route.snapshot.queryParamMap.get('q')?.trim() ?? '';
    this.form.patchValue({ keywords: initialQ }, { emitEvent: false });
    this.search.runSearch(initialQ ? { keywords: initialQ } : {});

    // Later URL changes (e.g. header search while already on this page).
    this.route.queryParamMap
      .pipe(
        map((params) => params.get('q')?.trim() ?? ''),
        distinctUntilChanged(),
        skip(1),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((q) => {
        const formKw = (this.form.controls.keywords.value ?? '').trim();
        if (formKw === q) {
          // Sidebar already searched and synced the URL — don't reset filters.
          return;
        }
        // Header (or external) navigation: fresh keyword search.
        this.form.reset(
          {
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
            keywords: q,
            sortBy: 'createdAt_desc',
          },
          { emitEvent: false }
        );
        this.search.runSearch(q ? { keywords: q } : {});
      });

    this.form.valueChanges
      .pipe(debounceTime(400), takeUntilDestroyed(this.destroyRef))
      .subscribe((value) => {
        const keywords = (value.keywords ?? '').trim();
        this.search.patchFilters({
          make: value.make || '',
          model: value.model || '',
          minPrice: value.minPrice,
          maxPrice: value.maxPrice,
          minYear: value.minYear,
          maxYear: value.maxYear,
          fuelType: (value.fuelType as never) || '',
          transmission: (value.transmission as never) || '',
          bodyType: (value.bodyType as never) || '',
          colour: value.colour || '',
          minMileage: value.minMileage,
          maxMileage: value.maxMileage,
          doors: value.doors,
          seats: value.seats,
          postcode: value.postcode || '',
          radiusMiles: value.radiusMiles,
          keywords,
          sortBy: value.sortBy || 'createdAt_desc',
        });

        const urlQ = this.route.snapshot.queryParamMap.get('q')?.trim() ?? '';
        if (keywords !== urlQ) {
          void this.router.navigate(['/search'], {
            queryParams: keywords ? { q: keywords } : {},
            replaceUrl: true,
          });
        }
      });
  }

  onPage(event: PageEvent): void {
    this.search.patchFilters({ page: event.pageIndex, size: event.pageSize }, false);
  }

  reset(): void {
    this.form.reset(
      {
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
      },
      { emitEvent: false }
    );
    this.search.runSearch();
    void this.router.navigate(['/search']);
  }
}

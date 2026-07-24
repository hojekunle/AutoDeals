import { DatePipe, TitleCasePipe } from '@angular/common';

import { Component, inject, OnInit, signal } from '@angular/core';

import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';

import { RouterLink } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';

import { MatChipsModule } from '@angular/material/chips';

import { MatFormFieldModule } from '@angular/material/form-field';

import { MatInputModule } from '@angular/material/input';

import { MatSelectModule } from '@angular/material/select';

import { AuthService } from '../../../core/auth/auth.service';

import { VehicleListing } from '../../../core/models/vehicle.model';

import { VehicleService } from '../../../core/services/vehicle.service';

import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';

import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';

import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';



@Component({

  selector: 'app-portal-listings',

  standalone: true,

  imports: [

    RouterLink,

    DatePipe,

    TitleCasePipe,

    ReactiveFormsModule,

    MatButtonModule,

    MatChipsModule,

    MatFormFieldModule,

    MatInputModule,

    MatSelectModule,

    CurrencyGbpPipe,

    EmptyStateComponent,

    LoadingSpinnerComponent,

  ],

  templateUrl: './portal-listings.html',

  styleUrl: './portal-listings.scss',

})

export class PortalListingsComponent implements OnInit {

  private readonly vehicles = inject(VehicleService);

  private readonly auth = inject(AuthService);



  readonly listings = signal<VehicleListing[]>([]);

  readonly loading = signal(false);

  readonly page = signal(0);

  readonly pageSize = signal(10);

  readonly totalPages = signal(1);

  readonly totalElements = signal(0);

  readonly jumpPage = new FormControl(1, { nonNullable: true, validators: [Validators.min(1)] });



  ngOnInit(): void {

    this.reload();

  }



  setPageSize(size: number): void {

    this.pageSize.set(size);

    this.page.set(0);

    this.jumpPage.setValue(1);

    this.reload();

  }



  prevPage(): void {

    if (this.page() <= 0) return;

    this.page.update((p) => p - 1);

    this.jumpPage.setValue(this.page() + 1);

    this.reload();

  }



  nextPage(): void {

    if (this.page() >= this.totalPages() - 1) return;

    this.page.update((p) => p + 1);

    this.jumpPage.setValue(this.page() + 1);

    this.reload();

  }



  jumpToPage(): void {

    const total = this.totalPages();

    let target = Math.floor(this.jumpPage.value || 1);

    target = Math.min(Math.max(target, 1), total);

    this.jumpPage.setValue(target);

    this.page.set(target - 1);

    this.reload();

  }



  private reload(): void {

    const sellerId = this.auth.user()?.id;

    if (!sellerId) return;

    this.loading.set(true);

    this.vehicles.getBySeller(sellerId, this.page(), this.pageSize()).subscribe({

      next: (res) => {

        this.listings.set(res.content ?? []);

        this.page.set(res.page ?? 0);

        this.totalPages.set(res.totalPages ?? 1);

        this.totalElements.set(res.totalElements ?? 0);

        this.jumpPage.setValue((res.page ?? 0) + 1);

        this.loading.set(false);

      },

      error: () => this.loading.set(false),

    });

  }

}


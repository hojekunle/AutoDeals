import { TitleCasePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';

import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';

import { MatCheckboxModule } from '@angular/material/checkbox';

import { MatFormFieldModule } from '@angular/material/form-field';

import { MatInputModule } from '@angular/material/input';

import { MatSelectModule } from '@angular/material/select';

import { AuthService } from '../../../core/auth/auth.service';

import {

  BodyType,

  FuelType,

  ListingDraft,

  TransmissionType,

  VehicleListing,

} from '../../../core/models/vehicle.model';

import { CatalogService } from '../../../core/services/catalog.service';

import { NotificationService } from '../../../core/services/notification.service';

import { VehicleService } from '../../../core/services/vehicle.service';

import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';



@Component({

  selector: 'app-portal-listing-form',

  standalone: true,

  imports: [

    ReactiveFormsModule,

    RouterLink,

    MatButtonModule,

    MatCheckboxModule,

    MatFormFieldModule,

    MatInputModule,

    MatSelectModule,
    TitleCasePipe,
    LoadingSpinnerComponent,

  ],

  templateUrl: './portal-listing-form.html',

  styleUrl: './portal-listing-form.scss',

})

export class PortalListingFormComponent implements OnInit {

  private readonly fb = inject(FormBuilder);

  private readonly route = inject(ActivatedRoute);

  private readonly router = inject(Router);

  private readonly vehicles = inject(VehicleService);

  readonly catalog = inject(CatalogService);

  private readonly notify = inject(NotificationService);

  readonly auth = inject(AuthService);



  readonly loading = signal(false);

  readonly saving = signal(false);

  readonly isEdit = signal(false);

  readonly listingId = signal<string | null>(null);



  readonly fuelTypes: FuelType[] = ['PETROL', 'DIESEL', 'HYBRID', 'ELECTRIC', 'PLUGIN_HYBRID', 'OTHER'];

  readonly transmissions: TransmissionType[] = ['MANUAL', 'AUTOMATIC', 'SEMI_AUTOMATIC', 'CVT'];

  readonly bodyTypes: BodyType[] = [

    'HATCHBACK',

    'SALOON',

    'ESTATE',

    'SUV',

    'COUPE',

    'CONVERTIBLE',

    'MPV',

    'PICKUP',

    'VAN',

    'OTHER',

  ];



  readonly form = this.fb.nonNullable.group({

    makeId: ['', Validators.required],

    modelId: ['', Validators.required],

    title: ['', Validators.required],

    description: ['', Validators.required],

    year: [new Date().getFullYear(), [Validators.required, Validators.min(1980)]],

    mileage: [0, [Validators.required, Validators.min(0)]],

    price: [0, [Validators.required, Validators.min(1)]],

    fuelType: ['PETROL' as FuelType, Validators.required],

    transmission: ['AUTOMATIC' as TransmissionType, Validators.required],

    bodyType: ['SALOON' as BodyType, Validators.required],

    doors: [4],

    seats: [5],

    colour: [''],

    postcode: [''],

    city: [''],

    region: [''],

    publish: [true],

    imageUrls: this.fb.array([this.fb.nonNullable.control('', Validators.required)]),

  });



  ngOnInit(): void {

    this.catalog.loadMakes();

    this.form.controls.makeId.valueChanges.subscribe((makeId) => {

      this.form.controls.modelId.setValue('');

      if (makeId) {

        this.catalog.loadModels(makeId).subscribe();

      } else {

        this.catalog.clearModels();

      }

    });



    this.route.paramMap.subscribe((params) => {
      const id = params.get('id');
      const isNew = this.route.snapshot.routeConfig?.path === 'listings/new';
      if (isNew || !id) {
        this.isEdit.set(false);
        return;
      }
      this.isEdit.set(true);
      this.listingId.set(id);
      this.loading.set(true);
      this.vehicles.getById(id).subscribe({
        next: (listing) => {
          this.patchListing(listing);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
    });

  }



  get imageUrls(): FormArray {

    return this.form.controls.imageUrls;

  }



  addImageField(): void {

    this.imageUrls.push(this.fb.nonNullable.control(''));

  }



  removeImageField(index: number): void {

    if (this.imageUrls.length <= 1) return;

    this.imageUrls.removeAt(index);

  }



  submit(): void {

    if (this.form.invalid) {

      this.form.markAllAsTouched();

      return;

    }

    const raw = this.form.getRawValue();

    const imageUrls = raw.imageUrls.map((u) => u.trim()).filter(Boolean);

    if (!imageUrls.length) {

      this.notify.warning('Add at least one image URL');

      return;

    }



    this.saving.set(true);

    const payload: ListingDraft = {

      ...raw,

      imageUrls,

      price: Number(raw.price),

      year: Number(raw.year),

      mileage: Number(raw.mileage),

      doors: Number(raw.doors) || undefined,

      seats: Number(raw.seats) || undefined,

    };



    const request$ = this.isEdit()

      ? this.vehicles.updateListing(this.listingId()!, {

          title: payload.title,

          description: payload.description,

          year: payload.year,

          mileage: payload.mileage,

          price: payload.price,

          fuelType: payload.fuelType,

          transmission: payload.transmission,

          bodyType: payload.bodyType,

          doors: payload.doors,

          seats: payload.seats,

          colour: payload.colour,

          imageUrls: payload.imageUrls,

          postcode: payload.postcode,

          city: payload.city,

          region: payload.region,

          publish: payload.publish,

        })

      : this.vehicles.createListing(payload);



    request$.subscribe({

      next: (saved) => {

        this.saving.set(false);

        this.notify.success(this.isEdit() ? 'Listing updated' : 'Listing created');

        void this.router.navigate(['/portal/listings', saved.id, 'edit']);

      },

      error: () => {

        this.saving.set(false);

        this.notify.error('Could not save listing');

      },

    });

  }



  private patchListing(v: VehicleListing): void {

    this.form.patchValue({

      makeId: v.makeId,

      modelId: v.modelId,

      title: v.title,

      description: v.description,

      year: v.year,

      mileage: v.mileage,

      price: v.price,

      fuelType: v.fuelType,

      transmission: v.transmission,

      bodyType: v.bodyType,

      doors: v.doors ?? 4,

      seats: v.seats ?? 5,

      colour: v.colour ?? '',

      postcode: v.postcode ?? '',

      city: v.city ?? '',

      region: v.region ?? '',

      publish: v.status === 'ACTIVE',

    });

    this.catalog.loadModels(v.makeId).subscribe();

    this.imageUrls.clear();

    (v.imageUrls?.length ? v.imageUrls : ['']).forEach((url) =>

      this.imageUrls.push(this.fb.nonNullable.control(url, Validators.required))

    );

    this.form.controls.makeId.disable();

    this.form.controls.modelId.disable();

  }

}


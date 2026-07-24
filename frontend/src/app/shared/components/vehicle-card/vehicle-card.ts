import { TitleCasePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { VehicleListing } from '../../../core/models/vehicle.model';
import { MileagePipe } from '../../pipes/mileage.pipe';
import { carImage } from '../../utils/car-images';
import { PriceDisplayComponent } from '../price-display/price-display';

@Component({
  selector: 'app-vehicle-card',
  standalone: true,
  imports: [
    RouterLink,
    TitleCasePipe,
    MatButtonModule,
    MatChipsModule,
    MatIconModule,
    MileagePipe,
    PriceDisplayComponent,
  ],
  templateUrl: './vehicle-card.html',
  styleUrl: './vehicle-card.scss',
})
export class VehicleCardComponent {
  readonly vehicle = input.required<VehicleListing>();
  readonly imageUrl = computed(() => carImage(this.vehicle().imageUrls?.[0]));

  onImgError(event: Event): void {
    const img = event.target as HTMLImageElement;
    img.src = carImage(undefined);
  }
}

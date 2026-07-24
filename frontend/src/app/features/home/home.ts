import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AuctionService } from '../../core/services/auction.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { CurrencyGbpPipe } from '../../shared/pipes/currency-gbp.pipe';
import { VehicleCardComponent } from '../../shared/components/vehicle-card/vehicle-card';
import { BrandLogoComponent } from '../../shared/components/brand-logo/brand-logo';
import { CAR_IMAGE_FALLBACKS } from '../../shared/utils/car-images';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    MatButtonModule,
    MatIconModule,
    VehicleCardComponent,
    CurrencyGbpPipe,
    BrandLogoComponent,
  ],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class HomeComponent implements OnInit {
  readonly vehicles = inject(VehicleService);
  readonly auctions = inject(AuctionService);
  readonly fallbackImage = CAR_IMAGE_FALLBACKS[0];

  ngOnInit(): void {
    this.vehicles.loadFeatured();
    this.auctions.loadAll();
  }
}

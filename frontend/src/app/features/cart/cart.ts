import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CartItem } from '../../core/models/cart.model';
import { CartService } from '../../core/services/cart.service';
import { CurrencyGbpPipe } from '../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner';
import { carImage } from '../../shared/utils/car-images';
import { feesForVehiclePrice, FEE_SCHEDULE_COPY } from '../../shared/utils/fee-schedule';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './cart.html',
  styleUrl: './cart.scss',
})
export class CartComponent implements OnInit {
  readonly cart = inject(CartService);
  readonly feeCopy = FEE_SCHEDULE_COPY;

  ngOnInit(): void {
    this.cart.load().subscribe();
  }

  imageFor(item: CartItem, index: number): string {
    return carImage(item.imageUrl, index);
  }

  feesFor(item: CartItem) {
    return feesForVehiclePrice(item.lineTotal || item.unitPrice * item.quantity);
  }

  remove(listingId: string): void {
    this.cart.removeItem(listingId).subscribe();
  }
}

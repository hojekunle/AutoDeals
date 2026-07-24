import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { switchMap } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { CartService } from '../../core/services/cart.service';
import { NotificationService } from '../../core/services/notification.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { WatchlistService } from '../../core/services/watchlist.service';
import { ImageGalleryComponent } from '../../shared/components/image-gallery/image-gallery';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner';
import { PriceDisplayComponent } from '../../shared/components/price-display/price-display';
import { MileagePipe } from '../../shared/pipes/mileage.pipe';

@Component({
  selector: 'app-vehicle-detail',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    TitleCasePipe,
    MatButtonModule,
    MatIconModule,
    PriceDisplayComponent,
    LoadingSpinnerComponent,
    ImageGalleryComponent,
    MileagePipe,
  ],
  templateUrl: './vehicle-detail.html',
  styleUrl: './vehicle-detail.scss',
})
export class VehicleDetailComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly vehicles = inject(VehicleService);
  private readonly watchlist = inject(WatchlistService);
  readonly cart = inject(CartService);
  private readonly notify = inject(NotificationService);
  readonly auth = inject(AuthService);

  readonly vehicle = toSignal(
    this.route.paramMap.pipe(switchMap((p) => this.vehicles.getById(p.get('id') || ''))),
    { initialValue: null }
  );

  readonly inCart = computed(() =>
    this.cart.cart().items.some((i) => i.listingId === this.vehicle()?.id)
  );

  addToCart(): void {
    const v = this.vehicle();
    if (!v) return;
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/auth/login'], {
        queryParams: { returnUrl: `/vehicles/${v.id}` },
      });
      this.notify.warning('Sign in to add cars to your cart');
      return;
    }
    this.cart
      .addItem(v.id, 1, {
        title: v.title,
        unitPrice: v.price,
        imageUrl: v.imageUrls?.[0],
      })
      .subscribe({
        next: () => {
          const ref = this.notify.success('Added to cart', 'View cart', 4000);
          ref.onAction().subscribe(() => void this.router.navigate(['/cart']));
        },
        error: () => this.notify.error('Could not add to cart'),
      });
  }

  watch(): void {
    const v = this.vehicle();
    if (!v) return;
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/auth/login'], {
        queryParams: { returnUrl: `/vehicles/${v.id}` },
      });
      this.notify.warning('Sign in to save watches');
      return;
    }
    this.watchlist.watch(v.id).subscribe(() => this.notify.success('Added to watchlist'));
  }

  report(): void {
    const v = this.vehicle();
    if (!v) return;
    this.vehicles
      .report(v.id, 'Reported from vehicle detail page')
      .subscribe(() => this.notify.info('Report submitted'));
  }
}

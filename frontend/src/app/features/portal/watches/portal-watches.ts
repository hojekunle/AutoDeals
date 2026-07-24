import { TitleCasePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { WatchlistService } from '../../../core/services/watchlist.service';
import { VehicleListing } from '../../../core/models/vehicle.model';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-portal-watches',
  standalone: true,
  imports: [
    RouterLink,
    TitleCasePipe,
    MatButtonModule,
    MatChipsModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './portal-watches.html',
  styleUrl: './portal-watches.scss',
})
export class PortalWatchesComponent implements OnInit {
  private readonly watchlist = inject(WatchlistService);
  private readonly notify = inject(NotificationService);

  readonly items = signal<VehicleListing[]>([]);
  readonly loading = signal(false);

  ngOnInit(): void {
    this.reload();
  }

  remove(listingId: string): void {
    this.watchlist.remove(listingId);
    this.items.update((list) => list.filter((v) => v.id !== listingId));
    this.notify.info('Removed from watchlist');
  }

  private reload(): void {
    this.loading.set(true);
    this.watchlist.loadListings().subscribe({
      next: (list) => {
        this.items.set(list);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}

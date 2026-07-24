import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { interval, map, of, switchMap, tap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { Auction, Bid } from '../../../core/models/auction.model';
import { AuctionRealtimeService } from '../../../core/services/auction-realtime.service';
import { AuctionService } from '../../../core/services/auction.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MileagePipe } from '../../../shared/pipes/mileage.pipe';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';
import { ImageGalleryComponent } from '../../../shared/components/image-gallery/image-gallery';

@Component({
  selector: 'app-auction-room',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    TitleCasePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    CurrencyGbpPipe,
    MileagePipe,
    LoadingSpinnerComponent,
    ImageGalleryComponent,
  ],
  templateUrl: './auction-room.html',
  styleUrl: './auction-room.scss',
})
export class AuctionRoomComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auctionService = inject(AuctionService);
  private readonly realtime = inject(AuctionRealtimeService);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(AuthService);

  readonly auction = signal<Auction | null>(null);
  readonly bids = signal<Bid[]>([]);
  readonly now = toSignal(interval(1000).pipe(map(() => Date.now())), {
    initialValue: Date.now(),
  });

  readonly highestBid = computed(
    () => this.realtime.highestBid() ?? this.auction()?.currentHighestBid ?? this.auction()?.startingBid ?? 0
  );
  readonly bidCount = computed(() => this.realtime.bidCount() || this.auction()?.bidCount || 0);
  readonly endsAt = computed(() => this.realtime.endsAt() ?? this.auction()?.endTime ?? null);
  readonly connected = this.realtime.connected;

  readonly remaining = computed(() => {
    const end = this.endsAt();
    if (!end) return '—';
    const ms = Math.max(0, new Date(end).getTime() - (this.now() ?? Date.now()));
    const s = Math.floor(ms / 1000);
    const h = Math.floor(s / 3600);
    const m = Math.floor((s % 3600) / 60);
    const sec = s % 60;
    return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${sec
      .toString()
      .padStart(2, '0')}`;
  });

  readonly isLive = computed(() => this.auction()?.status === 'LIVE');
  readonly isUpcoming = computed(() => this.auction()?.status === 'SCHEDULED');

  readonly amount = new FormControl<number | null>(null, {
    validators: [Validators.required, Validators.min(1)],
  });

  ngOnInit(): void {
    this.route.paramMap
      .pipe(
        switchMap((p) => this.auctionService.getById(p.get('id') || '')),
        tap((auction) => {
          this.auction.set(auction);
          this.amount.setValue(auction.minimumNextBid);
          if (auction.status === 'LIVE') {
            this.realtime.connect(auction.id, {
              highestBid: auction.currentHighestBid ?? auction.startingBid,
              bidCount: auction.bidCount,
              endsAt: auction.endTime,
            });
          }
        }),
        switchMap((auction) =>
          auction.status === 'LIVE' ? this.auctionService.getBids(auction.id) : of([] as Bid[])
        ),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((bids) => this.bids.set(bids));

    this.destroyRef.onDestroy(() => this.realtime.disconnect());
  }

  placeBid(): void {
    const auction = this.auction();
    const value = this.amount.value;
    if (!auction || auction.status !== 'LIVE' || value == null) return;
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/auth/login'], {
        queryParams: { returnUrl: `/auctions/${auction.id}` },
      });
      return;
    }
    this.realtime.sendBid(value, this.auth.user()?.id);
    this.auctionService.placeBid(auction.id, { amount: value }).subscribe({
      next: (bid) => this.bids.update((list) => [bid, ...list]),
      error: () => undefined,
    });
    this.amount.setValue(value + (auction.bidIncrement || 100));
  }
}

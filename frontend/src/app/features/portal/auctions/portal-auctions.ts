import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { forkJoin, map } from 'rxjs';
import { AuctionService } from '../../../core/services/auction.service';
import { Bid } from '../../../core/models/auction.model';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

interface MyBidRow extends Bid {
  listingTitle?: string;
  auctionStatus?: string;
}

@Component({
  selector: 'app-portal-auctions',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    MatButtonModule,
    MatChipsModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './portal-auctions.html',
  styleUrl: './portal-auctions.scss',
})
export class PortalAuctionsComponent implements OnInit {
  private readonly auctions = inject(AuctionService);

  readonly bids = signal<MyBidRow[]>([]);
  readonly loading = signal(false);

  ngOnInit(): void {
    this.loading.set(true);
    this.auctions.getMyBids().subscribe({
      next: (bids) => {
        if (!bids.length) {
          this.bids.set([]);
          this.loading.set(false);
          return;
        }
        forkJoin(
          bids.map((bid) =>
            this.auctions.getById(bid.auctionId).pipe(
              map((auction) => ({
                ...bid,
                listingTitle: auction.listingTitle,
                auctionStatus: auction.status,
              }))
            )
          )
        ).subscribe({
          next: (rows) => {
            this.bids.set(rows);
            this.loading.set(false);
          },
          error: () => {
            this.bids.set(bids);
            this.loading.set(false);
          },
        });
      },
      error: () => {
        this.bids.set([]);
        this.loading.set(false);
      },
    });
  }
}

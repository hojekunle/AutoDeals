import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { AuctionService } from '../../../core/services/auction.service';
import { Auction } from '../../../core/models/auction.model';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';

@Component({
  selector: 'app-portal-bids',
  standalone: true,
  imports: [RouterLink, MatButtonModule, CurrencyGbpPipe, EmptyStateComponent],
  templateUrl: './portal-bids.html',
  styleUrl: './portal-bids.scss',
})
export class PortalBidsComponent implements OnInit {
  private readonly auctions = inject(AuctionService);
  readonly lots = signal<Auction[]>([]);

  ngOnInit(): void {
    this.auctions.loadAll();
    // Demo: treat live auctions as active bids interest
    queueMicrotask(() => this.lots.set(this.auctions.auctions().filter((a) => a.status === 'LIVE')));
    setTimeout(() => this.lots.set(this.auctions.auctions().filter((a) => a.status === 'LIVE')), 300);
  }
}

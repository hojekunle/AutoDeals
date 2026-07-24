import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatTabsModule } from '@angular/material/tabs';
import { AuctionService } from '../../../core/services/auction.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { MileagePipe } from '../../../shared/pipes/mileage.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';
import { ImageGalleryComponent } from '../../../shared/components/image-gallery/image-gallery';

@Component({
  selector: 'app-auction-list',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    TitleCasePipe,
    MatButtonModule,
    MatChipsModule,
    MatTabsModule,
    CurrencyGbpPipe,
    MileagePipe,
    EmptyStateComponent,
    ImageGalleryComponent,
  ],
  templateUrl: './auction-list.html',
  styleUrl: './auction-list.scss',
})
export class AuctionListComponent implements OnInit {
  readonly auctions = inject(AuctionService);
  selectedTab = 0;

  ngOnInit(): void {
    this.auctions.loadAll();
  }
}

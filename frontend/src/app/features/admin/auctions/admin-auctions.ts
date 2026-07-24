import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Auction } from '../../../core/models/auction.model';
import { AuctionService } from '../../../core/services/auction.service';
import { NotificationService } from '../../../core/services/notification.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state';

@Component({
  selector: 'app-admin-auctions',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
  ],
  templateUrl: './admin-auctions.html',
  styleUrl: './admin-auctions.scss',
})
export class AdminAuctionsComponent implements OnInit {
  private readonly auctionsApi = inject(AuctionService);
  private readonly fb = inject(FormBuilder);
  private readonly notify = inject(NotificationService);

  readonly completed = signal<Auction[]>([]);
  readonly busyId = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    newStartTime: ['', Validators.required],
    newEndTime: ['', Validators.required],
  });

  ngOnInit(): void {
    this.reload();
    const start = new Date(Date.now() + 86400000 * 2);
    const end = new Date(start.getTime() + 86400000 * 3);
    this.form.patchValue({
      newStartTime: start.toISOString().slice(0, 16),
      newEndTime: end.toISOString().slice(0, 16),
    });
  }

  reload(): void {
    this.auctionsApi.loadCompleted().subscribe((items) => this.completed.set(items));
  }

  requeue(auction: Auction): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.busyId.set(auction.id);
    this.auctionsApi
      .requeue(auction.id, {
        newStartTime: new Date(v.newStartTime).toISOString(),
        newEndTime: new Date(v.newEndTime).toISOString(),
      })
      .subscribe({
        next: () => {
          this.busyId.set(null);
          this.notify.success('Auction moved to upcoming');
          this.reload();
        },
        error: () => {
          this.busyId.set(null);
          this.notify.error('Requeue failed');
        },
      });
  }
}

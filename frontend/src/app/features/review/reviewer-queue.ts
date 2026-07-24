import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { AuthService } from '../../core/auth/auth.service';
import { Auction } from '../../core/models/auction.model';
import { AuctionService } from '../../core/services/auction.service';
import { NotificationService } from '../../core/services/notification.service';
import { CurrencyGbpPipe } from '../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state';
import { BreadcrumbsComponent } from '../../shared/components/breadcrumbs/breadcrumbs';
import { CAR_IMAGE_FALLBACKS } from '../../shared/utils/car-images';

@Component({
  selector: 'app-reviewer-queue',
  standalone: true,
  imports: [
    DatePipe,
    RouterLink,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
    BreadcrumbsComponent,
  ],
  templateUrl: './reviewer-queue.html',
  styleUrl: './reviewer-queue.scss',
})
export class ReviewerQueueComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly notify = inject(NotificationService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly auctions = inject(AuctionService);
  readonly fallbackImage = CAR_IMAGE_FALLBACKS[5];
  readonly selected = signal<Auction | null>(null);

  readonly rejectForm = this.fb.nonNullable.group({
    reason: ['', [Validators.required, Validators.minLength(8)]],
  });

  readonly approveForm = this.fb.nonNullable.group({
    notes: ['Looks good — approved for the requested go-live window.'],
  });

  ngOnInit(): void {
    if (!this.auth.isAuthenticated()) {
      void this.router.navigate(['/auth/login'], { queryParams: { returnUrl: '/review' } });
      return;
    }
    if (!this.auth.isReviewer()) {
      void this.router.navigate(['/']);
      return;
    }
    this.auctions.loadPendingReview();
  }

  select(auction: Auction): void {
    this.selected.set(auction);
    this.rejectForm.reset({ reason: '' });
  }

  approve(auction: Auction): void {
    this.auctions
      .approve(auction.id, {
        notes: this.approveForm.controls.notes.value,
        confirmedStartTime: auction.requestedStartTime ?? auction.startTime,
        confirmedEndTime: auction.requestedEndTime ?? auction.endTime,
      })
      .subscribe({
        next: () => {
          this.notify.success('Auction approved — moved to Upcoming');
          this.selected.set(null);
        },
        error: () => this.notify.error('Approve failed — sign in as reviewer'),
      });
  }

  reject(auction: Auction): void {
    if (this.rejectForm.invalid) {
      this.rejectForm.markAllAsTouched();
      return;
    }
    this.auctions.reject(auction.id, this.rejectForm.controls.reason.value).subscribe({
      next: () => {
        this.notify.success('Auction rejected');
        this.selected.set(null);
      },
      error: () => this.notify.error('Reject failed — sign in as reviewer'),
    });
  }
}

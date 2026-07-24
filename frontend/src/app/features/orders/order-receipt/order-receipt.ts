import { DatePipe, isPlatformBrowser, TitleCasePipe } from '@angular/common';
import { Component, inject, PLATFORM_ID, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { switchMap } from 'rxjs';
import { Order } from '../../../core/models/order.model';
import { NotificationService } from '../../../core/services/notification.service';
import { OrderService } from '../../../core/services/order.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';
import { BrandLogoComponent } from '../../../shared/components/brand-logo/brand-logo';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner';

@Component({
  selector: 'app-order-receipt',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe,
    TitleCasePipe,
    MatButtonModule,
    CurrencyGbpPipe,
    BrandLogoComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './order-receipt.html',
  styleUrl: './order-receipt.scss',
})
export class OrderReceiptComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly orders = inject(OrderService);
  private readonly notify = inject(NotificationService);
  private readonly platformId = inject(PLATFORM_ID);

  private readonly orderSignal = signal<Order | null>(null);
  readonly order = this.orderSignal.asReadonly();
  readonly payingRemainder = signal(false);

  constructor() {
    this.route.paramMap
      .pipe(switchMap((p) => this.orders.getById(p.get('id') || '')))
      .subscribe((o) => this.orderSignal.set(o));
  }

  payRemainder(): void {
    const current = this.orderSignal();
    if (!current) return;
    this.payingRemainder.set(true);
    this.orders.confirmRemainder(current.id).subscribe({
      next: (updated) => {
        this.orderSignal.set(updated);
        this.payingRemainder.set(false);
        this.notify.success('Remainder paid — buyer and seller notified', 'OK', 3500);
      },
      error: () => {
        this.payingRemainder.set(false);
        this.notify.error('Remainder payment failed');
      },
    });
  }

  print(): void {
    if (isPlatformBrowser(this.platformId)) {
      window.print();
    }
  }
}

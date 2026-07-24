import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { CartItem } from '../../core/models/cart.model';
import { CartService } from '../../core/services/cart.service';
import { NotificationService } from '../../core/services/notification.service';
import { OrderService } from '../../core/services/order.service';
import { CurrencyGbpPipe } from '../../shared/pipes/currency-gbp.pipe';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner';
import { carImage } from '../../shared/utils/car-images';
import { FEE_SCHEDULE_COPY } from '../../shared/utils/fee-schedule';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    CurrencyGbpPipe,
    EmptyStateComponent,
    LoadingSpinnerComponent,
  ],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class CheckoutComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly orders = inject(OrderService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);
  readonly cart = inject(CartService);

  readonly submitting = signal(false);
  readonly loading = signal(true);
  readonly clientSecret = signal<string | null>(null);
  readonly paymentIntentId = signal<string | null>(null);
  /** Snapshot so the page stays populated through the payment step. */
  readonly items = signal<CartItem[]>([]);
  readonly feeCopy = FEE_SCHEDULE_COPY;

  readonly form = this.fb.nonNullable.group({
    shippingLine1: ['', Validators.required],
    shippingLine2: [''],
    shippingCity: ['', Validators.required],
    shippingRegion: [''],
    shippingPostcode: ['', Validators.required],
    shippingCountry: ['GB', Validators.required],
    cardName: ['', Validators.required],
    cardNumber: ['4242 4242 4242 4242', Validators.required],
    cardExpiry: ['12/28', Validators.required],
    cardCvc: ['123', Validators.required],
  });

  ngOnInit(): void {
    this.cart.load().subscribe({
      next: (cart) => {
        this.items.set((cart.items ?? []).map((i) => ({ ...i })));
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  totals() {
    return this.cart.totals();
  }

  hasItems(): boolean {
    return this.items().length > 0;
  }

  imageFor(item: CartItem, index: number): string {
    return carImage(item.imageUrl, index);
  }

  startCheckout(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.hasItems()) {
      this.notify.warning('Your cart is empty');
      return;
    }
    this.items.set(this.cart.cart().items.map((i) => ({ ...i })));
    this.submitting.set(true);
    const v = this.form.getRawValue();
    this.orders
      .checkout({
        shippingLine1: v.shippingLine1,
        shippingLine2: v.shippingLine2 || undefined,
        shippingCity: v.shippingCity,
        shippingRegion: v.shippingRegion || undefined,
        shippingPostcode: v.shippingPostcode,
        shippingCountry: v.shippingCountry,
      })
      .subscribe({
        next: (order) => {
          this.clientSecret.set(order.clientSecret ?? 'pi_demo_secret_autodeals');
          this.paymentIntentId.set(order.stripePaymentIntentId ?? 'pi_demo_autodeals');
          this.submitting.set(false);
          this.notify.info('Ready to pay deposit — confirm to reserve the car', 'OK', 2800);
        },
        error: () => {
          this.submitting.set(false);
          this.notify.error('Checkout failed');
        },
      });
  }

  confirmPayment(): void {
    const pi = this.paymentIntentId();
    if (!pi) return;
    this.submitting.set(true);
    this.orders.confirmPayment(pi).subscribe({
      next: (order) => {
        this.submitting.set(false);
        this.cart.clear().subscribe();
        this.notify.success('Deposit paid — car taken off sale and reserved for you', 'OK', 3500);
        void this.router.navigate(['/orders', order.id]);
      },
      error: () => {
        this.submitting.set(false);
        this.notify.warning(
          'Deposit not completed — the car stays (or returns) on sale for others',
          'Close',
          4000
        );
      },
    });
  }
}

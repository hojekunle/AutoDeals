import { computed, Injectable, inject, signal } from '@angular/core';
import { catchError, Observable, of, tap } from 'rxjs';
import { Cart, CartItem, CartTotals } from '../models/cart.model';
import { escrowTotals } from '../../shared/utils/fee-schedule';
import { AuthService } from '../auth/auth.service';
import { ApiBase } from './api-base';

const EMPTY_CART: Cart = {
  id: 'local',
  buyerId: '',
  items: [],
  itemCount: 0,
  subtotal: 0,
  updatedAt: new Date().toISOString(),
};

export interface CartItemDraft {
  title?: string;
  unitPrice?: number;
  imageUrl?: string;
}

@Injectable({ providedIn: 'root' })
export class CartService extends ApiBase {
  private readonly auth = inject(AuthService);
  private readonly cartSignal = signal<Cart>(EMPTY_CART);
  private readonly loadingSignal = signal(false);

  readonly cart = this.cartSignal.asReadonly();
  readonly loading = this.loadingSignal.asReadonly();
  readonly itemCount = computed(() => this.cartSignal().itemCount);
  readonly totals = computed<CartTotals>(() => {
    const subtotal = this.computeSubtotal(this.cartSignal().items);
    const e = escrowTotals(subtotal);
    return {
      subtotal: e.subtotal,
      serviceCharge: e.serviceCharge,
      deposit: e.deposit,
      remainder: e.remainder,
      amountDueNow: e.amountDueNow,
      totalWithFees: e.totalWithFees,
      commission: e.serviceCharge,
      platformFee: e.serviceCharge,
      tax: 0,
      total: e.amountDueNow,
    };
  });

  load(): Observable<Cart> {
    if (!this.auth.isAuthenticated()) {
      this.cartSignal.set(EMPTY_CART);
      this.loadingSignal.set(false);
      return of(EMPTY_CART);
    }
    this.loadingSignal.set(true);
    return this.http.get<Cart>(this.url('/cart')).pipe(
      catchError(() => of(EMPTY_CART)),
      tap((cart) => {
        this.cartSignal.set(this.normalize(cart));
        this.loadingSignal.set(false);
      })
    );
  }

  addItem(listingId: string, quantity = 1, draft?: CartItemDraft): Observable<Cart> {
    return this.http.post<Cart>(this.url('/cart/items'), { listingId, quantity }).pipe(
      tap((cart) => this.cartSignal.set(this.normalize(cart))),
      catchError(() => {
        const current = this.cartSignal();
        const unitPrice = Number(draft?.unitPrice ?? 0);
        const existing = current.items.find((i) => i.listingId === listingId);
        let items = current.items;
        if (existing) {
          items = items.map((i) =>
            i.listingId === listingId
              ? {
                  ...i,
                  quantity: i.quantity + quantity,
                  lineTotal: (i.quantity + quantity) * i.unitPrice,
                }
              : i
          );
        } else {
          items = [
            ...items,
            {
              id: `local-${listingId}`,
              listingId,
              title: draft?.title ?? 'Vehicle added to cart',
              imageUrl: draft?.imageUrl,
              quantity,
              unitPrice,
              lineTotal: unitPrice * quantity,
            },
          ];
        }
        const next = this.recompute({ ...current, items });
        this.cartSignal.set(next);
        return of(next);
      })
    );
  }

  updateQuantity(listingId: string, quantity: number): Observable<Cart> {
    return this.http.put<Cart>(this.url(`/cart/items/${listingId}`), { quantity }).pipe(
      tap((cart) => this.cartSignal.set(this.normalize(cart))),
      catchError(() => {
        const items = this.cartSignal()
          .items.map((i) =>
            i.listingId === listingId
              ? { ...i, quantity, lineTotal: quantity * i.unitPrice }
              : i
          )
          .filter((i) => i.quantity > 0);
        const next = this.recompute({ ...this.cartSignal(), items });
        this.cartSignal.set(next);
        return of(next);
      })
    );
  }

  removeItem(listingId: string): Observable<Cart> {
    return this.http.delete<Cart>(this.url(`/cart/items/${listingId}`)).pipe(
      tap((cart) => this.cartSignal.set(this.normalize(cart))),
      catchError(() => {
        const items = this.cartSignal().items.filter((i) => i.listingId !== listingId);
        const next = this.recompute({ ...this.cartSignal(), items });
        this.cartSignal.set(next);
        return of(next);
      })
    );
  }

  clear(): Observable<void> {
    return this.http.delete<void>(this.url('/cart')).pipe(
      tap(() => this.cartSignal.set(EMPTY_CART)),
      catchError(() => {
        this.cartSignal.set(EMPTY_CART);
        return of(undefined);
      })
    );
  }

  private normalize(cart: Cart): Cart {
    const items = (cart?.items ?? []).map((item) => this.normalizeItem(item));
    const subtotal = this.computeSubtotal(items);
    return {
      ...EMPTY_CART,
      ...cart,
      items,
      itemCount: items.reduce((sum, i) => sum + i.quantity, 0),
      subtotal,
    };
  }

  private normalizeItem(item: CartItem): CartItem {
    const quantity = Number(item.quantity ?? 1);
    const unitPrice = Number(item.unitPrice ?? 0);
    const lineTotal = Number(item.lineTotal ?? unitPrice * quantity);
    return { ...item, quantity, unitPrice, lineTotal };
  }

  private recompute(cart: Cart): Cart {
    const items = cart.items.map((item) => this.normalizeItem(item));
    return {
      ...cart,
      items,
      itemCount: items.reduce((sum, i) => sum + i.quantity, 0),
      subtotal: this.computeSubtotal(items),
      updatedAt: new Date().toISOString(),
    };
  }

  private computeSubtotal(items: CartItem[]): number {
    return items.reduce((sum, i) => sum + Number(i.lineTotal ?? 0), 0);
  }
}

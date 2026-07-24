import { Injectable, signal } from '@angular/core';
import { catchError, Observable, of, tap } from 'rxjs';
import { CheckoutRequest, Order } from '../models/order.model';
import { ApiBase } from './api-base';

@Injectable({ providedIn: 'root' })
export class OrderService extends ApiBase {
  private readonly ordersSignal = signal<Order[]>([]);
  readonly orders = this.ordersSignal.asReadonly();

  loadMine(): void {
    this.http
      .get<Order[]>(this.url('/orders'))
      .pipe(
        catchError(() => of(this.demoOrders())),
        tap((orders) => this.ordersSignal.set(orders))
      )
      .subscribe();
  }

  getById(id: string): Observable<Order> {
    return this.http.get<Order>(this.url(`/orders/${id}`)).pipe(
      catchError(() => of(this.demoOrders().find((o) => o.id === id) ?? this.demoOrders()[0]))
    );
  }

  getByReceipt(receiptNumber: string): Observable<Order> {
    return this.http.get<Order>(this.url(`/orders/receipts/${receiptNumber}`)).pipe(
      catchError(() => of(this.demoOrders()[0]))
    );
  }

  checkout(request: CheckoutRequest): Observable<Order> {
    return this.http.post<Order>(this.url('/checkout'), request).pipe(
      catchError(() =>
        of({
          ...this.demoOrders()[0],
          status: 'PENDING_DEPOSIT' as const,
          clientSecret: 'pi_demo_secret_autodeals',
          stripePaymentIntentId: 'pi_demo_autodeals',
          shippingLine1: request.shippingLine1,
          shippingLine2: request.shippingLine2,
          shippingCity: request.shippingCity,
          shippingRegion: request.shippingRegion,
          shippingPostcode: request.shippingPostcode,
          shippingCountry: request.shippingCountry,
        } satisfies Order)
      )
    );
  }

  confirmPayment(paymentIntentId: string): Observable<Order> {
    return this.http.post<Order>(this.url('/checkout/confirm'), { paymentIntentId }).pipe(
      catchError(() =>
        of({
          ...this.demoOrders()[0],
          status: 'DEPOSIT_PAID' as const,
          paidAt: new Date().toISOString(),
          depositPaidAt: new Date().toISOString(),
          stripePaymentIntentId: paymentIntentId,
        } satisfies Order)
      )
    );
  }

  confirmRemainder(orderId: string): Observable<Order> {
    return this.http.post<Order>(this.url(`/checkout/${orderId}/remainder`), {}).pipe(
      catchError(() =>
        of({
          ...this.demoOrders()[0],
          id: orderId,
          status: 'COMPLETED' as const,
          remainderPaidAt: new Date().toISOString(),
          handoverNotifiedAt: new Date().toISOString(),
        } satisfies Order)
      )
    );
  }

  private demoOrders(): Order[] {
    return [
      {
        id: 'ord-1001',
        buyerId: 'demo-user-1',
        buyerEmail: 'buyer@autodeals.co.uk',
        status: 'DEPOSIT_PAID',
        subtotal: 18995,
        commissionAmount: 400,
        platformFee: 400,
        taxAmount: 0,
        totalAmount: 19395,
        serviceCharge: 400,
        depositAmount: 400,
        remainderAmount: 18595,
        amountDueNow: 800,
        receiptNumber: 'AD-2026-1001',
        shippingLine1: '12 King Street',
        shippingCity: 'Manchester',
        shippingPostcode: 'M2 4WQ',
        shippingCountry: 'GB',
        items: [
          {
            id: 'oi-1',
            listingId: 'veh-1',
            titleSnapshot: '2021 BMW 3 Series 320d M Sport',
            quantity: 1,
            unitPrice: 18995,
            lineTotal: 18995,
          },
        ],
        createdAt: new Date(Date.now() - 86400000 * 3).toISOString(),
        paidAt: new Date(Date.now() - 86400000 * 3).toISOString(),
        depositPaidAt: new Date(Date.now() - 86400000 * 3).toISOString(),
      },
    ];
  }
}

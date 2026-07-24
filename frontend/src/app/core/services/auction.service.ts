import { Injectable, signal } from '@angular/core';
import { catchError, map, Observable, of, tap } from 'rxjs';
import { DEMO_AUCTIONS } from '../../shared/data/demo-auctions';
import { CAR_IMAGE_FALLBACKS } from '../../shared/utils/car-images';
import { Auction, Bid, PlaceBidRequest, ReviewDecisionRequest } from '../models/auction.model';
import { ApiBase } from './api-base';

@Injectable({ providedIn: 'root' })
export class AuctionService extends ApiBase {
  private readonly listSignal = signal<Auction[]>([]);
  private readonly upcomingSignal = signal<Auction[]>([]);
  private readonly pendingSignal = signal<Auction[]>([]);

  readonly auctions = this.listSignal.asReadonly();
  readonly upcoming = this.upcomingSignal.asReadonly();
  readonly pendingReview = this.pendingSignal.asReadonly();

  loadAll(): void {
    this.loadLive();
    this.loadUpcoming();
  }

  loadLive(): void {
    this.http
      .get<Auction[]>(this.url('/auctions/live'))
      .pipe(
        catchError(() =>
          of(DEMO_AUCTIONS.filter((a) => a.status === 'LIVE'))
        ),
        tap((items) => {
          const source = items?.length ? items : DEMO_AUCTIONS.filter((a) => a.status === 'LIVE');
          this.listSignal.set(source.map((a, i) => this.withImage(a, i)));
        })
      )
      .subscribe();
  }

  loadUpcoming(): void {
    this.http
      .get<Auction[]>(this.url('/auctions/upcoming'))
      .pipe(
        catchError(() => of(DEMO_AUCTIONS.filter((a) => a.status === 'SCHEDULED'))),
        tap((items) => {
          const source =
            items?.length ? items : DEMO_AUCTIONS.filter((a) => a.status === 'SCHEDULED');
          this.upcomingSignal.set(source.map((a, i) => this.withImage(a, i + 2)));
        })
      )
      .subscribe();
  }

  loadPendingReview(): void {
    this.http
      .get<Auction[]>(this.url('/auctions/pending-review'))
      .pipe(
        catchError(() => of(DEMO_AUCTIONS.filter((a) => a.status === 'PENDING_REVIEW'))),
        tap((items) => {
          const source =
            items?.length ? items : DEMO_AUCTIONS.filter((a) => a.status === 'PENDING_REVIEW');
          this.pendingSignal.set(source.map((a, i) => this.withImage(a, i + 4)));
        })
      )
      .subscribe();
  }

  getById(id: string): Observable<Auction> {
    return this.http.get<Auction>(this.url(`/auctions/${id}`)).pipe(
      catchError(() => of(DEMO_AUCTIONS.find((a) => a.id === id) ?? DEMO_AUCTIONS[0])),
      map((a) => this.withImage(a))
    );
  }

  getBids(id: string): Observable<Bid[]> {
    return this.http.get<Bid[]>(this.url(`/auctions/${id}/bids`)).pipe(
      catchError(() =>
        of([
          {
            id: 'bid-1',
            auctionId: id,
            bidderId: 'u1',
            bidderName: 'Sam P.',
            amount: 18500,
            placedAt: new Date().toISOString(),
            winning: true,
          },
        ])
      )
    );
  }

  getMyBids(): Observable<Bid[]> {
    return this.http.get<Bid[]>(this.url('/auctions/me/bids')).pipe(catchError(() => of([])));
  }

  placeBid(id: string, request: PlaceBidRequest): Observable<Bid> {
    return this.http.post<Bid>(this.url(`/auctions/${id}/bids`), request);
  }

  approve(id: string, body: ReviewDecisionRequest = {}): Observable<Auction> {
    return this.http.post<Auction>(this.url(`/auctions/${id}/approve`), body).pipe(
      tap(() => {
        this.loadPendingReview();
        this.loadUpcoming();
      })
    );
  }

  reject(id: string, reason: string): Observable<Auction> {
    return this.http.post<Auction>(this.url(`/auctions/${id}/reject`), { reason }).pipe(
      tap(() => this.loadPendingReview())
    );
  }

  loadCompleted(): Observable<Auction[]> {
    return this.http.get<Auction[]>(this.url('/auctions/completed')).pipe(
      catchError(() => of([])),
      map((items) => items.map((a, i) => this.withImage(a, i)))
    );
  }

  requeue(
    id: string,
    body: { newStartTime: string; newEndTime: string }
  ): Observable<Auction> {
    return this.http.post<Auction>(this.url(`/auctions/${id}/requeue`), body).pipe(
      tap(() => this.loadUpcoming())
    );
  }

  private withImage(auction: Auction, index = 0): Auction {
    const fallbacks = [
      CAR_IMAGE_FALLBACKS[index % CAR_IMAGE_FALLBACKS.length],
      CAR_IMAGE_FALLBACKS[(index + 1) % CAR_IMAGE_FALLBACKS.length],
      CAR_IMAGE_FALLBACKS[(index + 2) % CAR_IMAGE_FALLBACKS.length],
    ];
    const imageUrls =
      auction.imageUrls?.length
        ? auction.imageUrls
        : auction.imageUrl
          ? [auction.imageUrl, ...fallbacks.slice(1)]
          : fallbacks;
    return {
      ...auction,
      imageUrls,
      imageUrl: auction.imageUrl || imageUrls[0],
    };
  }
}

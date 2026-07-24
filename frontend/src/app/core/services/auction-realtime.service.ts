import { isPlatformBrowser } from '@angular/common';
import { DestroyRef, inject, Injectable, PLATFORM_ID, signal } from '@angular/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../../environments/environment';
import { Bid } from '../models/auction.model';

@Injectable({ providedIn: 'root' })
export class AuctionRealtimeService {
  private readonly platformId = inject(PLATFORM_ID);
  private readonly destroyRef = inject(DestroyRef);
  private client: Client | null = null;
  private subscription: StompSubscription | null = null;
  private fallbackSocket: WebSocket | null = null;
  private auctionId: string | null = null;

  private readonly highestBidSignal = signal<number | null>(null);
  private readonly bidCountSignal = signal(0);
  private readonly endsAtSignal = signal<string | null>(null);
  private readonly connectedSignal = signal(false);
  private readonly lastBidSignal = signal<Bid | null>(null);

  readonly highestBid = this.highestBidSignal.asReadonly();
  readonly bidCount = this.bidCountSignal.asReadonly();
  readonly endsAt = this.endsAtSignal.asReadonly();
  readonly connected = this.connectedSignal.asReadonly();
  readonly lastBid = this.lastBidSignal.asReadonly();

  constructor() {
    this.destroyRef.onDestroy(() => this.disconnect());
  }

  connect(auctionId: string, seed?: { highestBid?: number; bidCount?: number; endsAt?: string }): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    this.disconnect();
    this.auctionId = auctionId;
    if (seed?.highestBid != null) this.highestBidSignal.set(seed.highestBid);
    if (seed?.bidCount != null) this.bidCountSignal.set(seed.bidCount);
    if (seed?.endsAt) this.endsAtSignal.set(seed.endsAt);

    try {
      this.connectStomp(auctionId);
    } catch {
      this.connectFallback(auctionId);
    }
  }

  disconnect(): void {
    this.subscription?.unsubscribe();
    this.subscription = null;
    if (this.client?.active) {
      void this.client.deactivate();
    }
    this.client = null;
    if (this.fallbackSocket) {
      this.fallbackSocket.close();
      this.fallbackSocket = null;
    }
    this.connectedSignal.set(false);
    this.auctionId = null;
  }

  sendBid(amount: number, bidderId?: string): void {
    if (!this.auctionId) return;
    if (this.client?.connected) {
      this.client.publish({
        destination: `/app/auction/${this.auctionId}/bid`,
        body: JSON.stringify({ amount, bidderId }),
      });
      return;
    }
    // Optimistic local update when offline / demo
    this.applyBid({
      id: `local-${Date.now()}`,
      auctionId: this.auctionId,
      bidderId: bidderId ?? 'you',
      bidderName: 'You',
      amount,
      placedAt: new Date().toISOString(),
      winning: true,
    });
  }

  private connectStomp(auctionId: string): void {
    const client = new Client({
      webSocketFactory: () => new SockJS(environment.wsUrl) as unknown as WebSocket,
      reconnectDelay: 4000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        this.connectedSignal.set(true);
        this.subscription = client.subscribe(`/topic/auction/${auctionId}`, (message: IMessage) => {
          this.handleMessage(message.body);
        });
      },
      onDisconnect: () => this.connectedSignal.set(false),
      onStompError: () => {
        this.connectedSignal.set(false);
        this.connectFallback(auctionId);
      },
      onWebSocketError: () => {
        this.connectedSignal.set(false);
      },
    });
    this.client = client;
    client.activate();
  }

  private connectFallback(auctionId: string): void {
    try {
      const wsBase = environment.wsUrl.replace(/^http/, 'ws');
      const socket = new WebSocket(`${wsBase}/auction/${auctionId}`);
      this.fallbackSocket = socket;
      socket.onopen = () => this.connectedSignal.set(true);
      socket.onclose = () => this.connectedSignal.set(false);
      socket.onerror = () => this.connectedSignal.set(false);
      socket.onmessage = (event) => this.handleMessage(String(event.data));
    } catch {
      this.connectedSignal.set(false);
    }
  }

  private handleMessage(body: string): void {
    try {
      const payload = JSON.parse(body) as Bid & {
        currentHighestBid?: number;
        bidCount?: number;
        endTime?: string;
      };
      if (payload.amount != null || payload.currentHighestBid != null) {
        this.applyBid({
          id: payload.id ?? `bid-${Date.now()}`,
          auctionId: payload.auctionId ?? this.auctionId ?? '',
          bidderId: payload.bidderId ?? '',
          bidderName: payload.bidderName ?? 'Bidder',
          amount: Number(payload.amount ?? payload.currentHighestBid ?? 0),
          placedAt: payload.placedAt ?? new Date().toISOString(),
          winning: payload.winning ?? true,
        });
      }
      if (payload.bidCount != null) this.bidCountSignal.set(payload.bidCount);
      if (payload.endTime) this.endsAtSignal.set(payload.endTime);
    } catch {
      // ignore malformed frames
    }
  }

  private applyBid(bid: Bid): void {
    this.lastBidSignal.set(bid);
    this.highestBidSignal.set(bid.amount);
    this.bidCountSignal.update((c) => c + 1);
  }
}

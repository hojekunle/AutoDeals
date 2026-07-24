import { isPlatformBrowser } from '@angular/common';
import { computed, inject, Injectable, PLATFORM_ID, signal } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, Observable, tap, throwError } from 'rxjs';
import {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  User,
  UserRole,
} from '../models/user.model';
import { ApiBase } from '../services/api-base';

const TOKEN_KEY = 'ad_access_token';
const REFRESH_KEY = 'ad_refresh_token';
const USER_KEY = 'ad_user';

@Injectable({ providedIn: 'root' })
export class AuthService extends ApiBase {
  private readonly platformId = inject(PLATFORM_ID);
  private readonly router = inject(Router);
  private readonly browser = isPlatformBrowser(this.platformId);

  private readonly userSignal = signal<User | null>(this.readUser());
  private readonly tokenSignal = signal<string | null>(this.readToken());

  readonly user = this.userSignal.asReadonly();
  readonly token = this.tokenSignal.asReadonly();
  readonly isAuthenticated = computed(() => !!this.tokenSignal() && !!this.userSignal());
  readonly isAdmin = computed(() => this.hasRole('ADMIN'));
  readonly isReviewer = computed(() => this.hasRole('REVIEWER') || this.hasRole('ADMIN'));
  readonly displayName = computed(() => {
    const u = this.userSignal();
    return u ? `${u.firstName} ${u.lastName}`.trim() || u.email : '';
  });

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(this.url('/auth/login'), request).pipe(
      tap((res) => this.persistAuth(res)),
      catchError((err) => throwError(() => err))
    );
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(this.url('/auth/register'), request).pipe(
      tap((res) => this.persistAuth(res)),
      catchError((err) => throwError(() => err))
    );
  }

  logout(): void {
    const token = this.tokenSignal();
    if (token) {
      this.http.post(this.url('/auth/logout'), {}).subscribe({ error: () => undefined });
    }
    this.clearAuth();
    void this.router.navigate(['/auth/login']);
  }

  hasRole(role: UserRole): boolean {
    return this.userSignal()?.roles?.includes(role) ?? false;
  }

  isSeller(): boolean {
    return this.hasRole('DEALER') || this.hasRole('PRIVATE_SELLER');
  }

  isBuyerPortal(): boolean {
    return this.hasRole('BUYER') && !this.isSeller();
  }

  portalHomeUrl(): string {
    if (this.isSeller()) return '/portal/listings';
    return '/portal/watches';
  }

  getAccessToken(): string | null {
    return this.tokenSignal();
  }

  /** Demo helper when API is offline */
  loginDemo(role: UserRole = 'BUYER'): void {
    const profiles: Record<string, { email: string; firstName: string; lastName: string }> = {
      ADMIN: { email: 'admin@autodeals.com', firstName: 'Platform', lastName: 'Admin' },
      REVIEWER: { email: 'reviewer@autodeals.com', firstName: 'Riley', lastName: 'Reviewer' },
      BUYER: { email: 'buyer@autodeals.com', firstName: 'Sam', lastName: 'Buyer' },
      DEALER: { email: 'dealer@autodeals.com', firstName: 'Premier', lastName: 'Motors' },
    };
    const profile = profiles[role] ?? profiles['BUYER'];
    const demo: AuthResponse = {
      userId: `demo-${role.toLowerCase()}`,
      email: profile.email,
      firstName: profile.firstName,
      lastName: profile.lastName,
      roles: [role],
      accessToken: `demo-token-${role.toLowerCase()}`,
      refreshToken: 'demo-refresh',
      tokenType: 'Bearer',
      expiresIn: 3600,
    };
    this.persistAuth(demo);
  }

  private persistAuth(res: AuthResponse): void {
    const user: User = {
      id: res.userId,
      email: res.email,
      firstName: res.firstName,
      lastName: res.lastName,
      roles: res.roles ?? [],
    };
    this.userSignal.set(user);
    this.tokenSignal.set(res.accessToken);
    if (this.browser) {
      localStorage.setItem(TOKEN_KEY, res.accessToken);
      localStorage.setItem(REFRESH_KEY, res.refreshToken);
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    }
  }

  private clearAuth(): void {
    this.userSignal.set(null);
    this.tokenSignal.set(null);
    if (this.browser) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(REFRESH_KEY);
      localStorage.removeItem(USER_KEY);
    }
  }

  private readToken(): string | null {
    if (!this.browser) return null;
    return localStorage.getItem(TOKEN_KEY);
  }

  private readUser(): User | null {
    if (!this.browser) return null;
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }
}

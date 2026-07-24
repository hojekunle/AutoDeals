import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { BrandLogoComponent } from '../../../shared/components/brand-logo/brand-logo';
import { BreadcrumbsComponent } from '../../../shared/components/breadcrumbs/breadcrumbs';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    BrandLogoComponent,
    BreadcrumbsComponent,
  ],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly error = signal<string | null>(null);
  readonly loading = signal(false);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        void this.router.navigateByUrl(this.postLoginUrl());
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Login failed. Check your email and password.');
      },
    });
  }

  private postLoginUrl(): string {
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    if (returnUrl && returnUrl.startsWith('/') && !returnUrl.startsWith('//')) {
      if (returnUrl.startsWith('/admin') && !this.auth.isAdmin()) {
        return this.defaultHome();
      }
      if (returnUrl.startsWith('/review') && !this.auth.isReviewer()) {
        return this.defaultHome();
      }
      return returnUrl;
    }
    return this.defaultHome();
  }

  private defaultHome(): string {
    if (this.auth.isAdmin()) return '/admin';
    if (this.auth.hasRole('REVIEWER') && !this.auth.isAdmin()) return '/review';
    return this.auth.portalHomeUrl();
  }
}

import { Component, computed, inject, OnInit } from '@angular/core';

import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';

import { MatIconModule } from '@angular/material/icon';

import { BrandLogoComponent } from '../../shared/components/brand-logo/brand-logo';

import { BreadcrumbsComponent } from '../../shared/components/breadcrumbs/breadcrumbs';

import { AuthService } from '../../core/auth/auth.service';



interface PortalLink {

  path: string;

  label: string;

  icon: string;

  exact: boolean;

}



@Component({

  selector: 'app-portal-layout',

  standalone: true,

  imports: [

    RouterOutlet,

    RouterLink,

    RouterLinkActive,

    MatIconModule,

    MatButtonModule,

    BrandLogoComponent,

    BreadcrumbsComponent,

  ],

  templateUrl: './portal-layout.html',

  styleUrl: './portal-layout.scss',

})

export class PortalLayoutComponent implements OnInit {

  readonly auth = inject(AuthService);

  private readonly router = inject(Router);



  readonly links = computed<PortalLink[]>(() => {

    if (this.auth.isSeller()) {

      return [

        { path: '/portal/listings', label: 'My Listings', icon: 'directions_car', exact: true },

        { path: '/portal/listings/new', label: 'Add listing', icon: 'add_circle', exact: true },

      ];

    }

    return [

      { path: '/portal/watches', label: 'My Watches', icon: 'favorite', exact: false },

      { path: '/portal/auctions', label: 'My Auctions', icon: 'gavel', exact: false },

      { path: '/portal/orders', label: 'My Orders', icon: 'receipt_long', exact: false },

    ];

  });



  readonly heading = computed(() =>

    this.auth.isSeller()

      ? { title: 'Seller workspace', subtitle: 'Manage inventory, photos, and listing performance.' }

      : { title: 'Buyer workspace', subtitle: 'Track watches, auction bids, and orders.' }

  );



  ngOnInit(): void {

    if (!this.auth.isAuthenticated()) {

      void this.router.navigate(['/auth/login'], { queryParams: { returnUrl: this.auth.portalHomeUrl() } });

    }

  }

}


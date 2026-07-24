import { NgTemplateOutlet } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-brand-logo',
  standalone: true,
  imports: [RouterLink, NgTemplateOutlet],
  templateUrl: './brand-logo.html',
  styleUrl: './brand-logo.scss',
})
export class BrandLogoComponent {
  /** Unique gradient id so multiple logos on one page don't clash. */
  readonly gradId = `ad-badge-${Math.random().toString(36).slice(2, 9)}`;

  /** When set, the logo links to this route (usually `/`). */
  readonly link = input<string | null>('/');
  /** Visual size: nav (default), hero, or compact auth/admin. */
  readonly size = input<'sm' | 'md' | 'lg'>('md');
  /** Light text on dark headers vs dark text on light cards. */
  readonly tone = input<'light' | 'dark'>('light');
  /** Optional subtitle under the wordmark (e.g. Admin Control). */
  readonly subtitle = input<string | null>(null);
  /** Show only the mark, or mark + wordmark. */
  readonly showWordmark = input(true);
}

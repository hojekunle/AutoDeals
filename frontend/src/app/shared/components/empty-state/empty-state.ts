import { Component, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [MatButtonModule, MatIconModule, RouterLink],
  template: `
    <div class="empty">
      <mat-icon>{{ icon() }}</mat-icon>
      <h3>{{ title() }}</h3>
      <p>{{ message() }}</p>
      @if (actionLabel() && actionLink()) {
        <a mat-flat-button color="primary" [routerLink]="actionLink()">{{ actionLabel() }}</a>
      }
    </div>
  `,
  styles: `
    .empty {
      display: grid;
      place-items: center;
      text-align: center;
      gap: 0.5rem;
      padding: 3rem 1.5rem;
      color: var(--ad-muted);
      border: 1px dashed var(--ad-border);
      background: color-mix(in srgb, var(--ad-surface) 80%, white);
    }
    mat-icon {
      font-size: 2.5rem;
      width: 2.5rem;
      height: 2.5rem;
      color: var(--ad-accent);
    }
    h3 {
      margin: 0.4rem 0 0;
      color: var(--ad-primary);
      font-family: var(--ad-font-display);
    }
    p {
      margin: 0 0 0.75rem;
      max-width: 28rem;
    }
  `,
})
export class EmptyStateComponent {
  readonly title = input('Nothing here yet');
  readonly message = input('Try adjusting your filters or check back soon.');
  readonly icon = input('search_off');
  readonly actionLabel = input<string | null>(null);
  readonly actionLink = input<string | null>(null);
}

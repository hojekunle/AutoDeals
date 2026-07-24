import { Component, input } from '@angular/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  imports: [MatProgressSpinnerModule],
  template: `
    <div class="wrap" [attr.aria-label]="label()">
      <mat-progress-spinner [diameter]="diameter()" mode="indeterminate" color="primary" />
      @if (label()) {
        <p>{{ label() }}</p>
      }
    </div>
  `,
  styles: `
    .wrap {
      display: grid;
      place-items: center;
      gap: 0.75rem;
      padding: 2rem;
      color: var(--ad-muted);
    }
    p {
      margin: 0;
      font-size: 0.9rem;
    }
  `,
})
export class LoadingSpinnerComponent {
  readonly label = input('Loading…');
  readonly diameter = input(42);
}

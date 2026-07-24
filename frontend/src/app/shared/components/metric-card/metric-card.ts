import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-metric-card',
  standalone: true,
  imports: [MatIconModule],
  template: `
    <div class="metric">
      <div class="top">
        <span class="label">{{ label() }}</span>
        @if (icon()) {
          <mat-icon>{{ icon() }}</mat-icon>
        }
      </div>
      <div class="value">{{ value() }}</div>
      @if (hint()) {
        <div class="hint">{{ hint() }}</div>
      }
    </div>
  `,
  styles: `
    .metric {
      background: var(--ad-surface);
      border: 1px solid var(--ad-border);
      padding: 1.1rem 1.2rem;
      min-height: 7rem;
    }
    .top {
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: var(--ad-muted);
      margin-bottom: 0.55rem;
    }
    .label {
      font-size: 0.82rem;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      font-weight: 600;
    }
    mat-icon {
      color: var(--ad-accent);
    }
    .value {
      font-family: var(--ad-font-display);
      font-size: 1.7rem;
      font-weight: 700;
      color: var(--ad-primary);
      letter-spacing: -0.03em;
    }
    .hint {
      margin-top: 0.35rem;
      font-size: 0.8rem;
      color: var(--ad-muted);
    }
  `,
})
export class MetricCardComponent {
  readonly label = input.required<string>();
  readonly value = input.required<string>();
  readonly hint = input<string | null>(null);
  readonly icon = input<string | null>(null);
}

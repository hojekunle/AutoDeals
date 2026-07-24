import { Component, computed, input } from '@angular/core';
import { CurrencyGbpPipe } from '../../pipes/currency-gbp.pipe';
import { feesForVehiclePrice } from '../../utils/fee-schedule';

@Component({
  selector: 'app-price-display',
  standalone: true,
  imports: [CurrencyGbpPipe],
  templateUrl: './price-display.html',
  styleUrl: './price-display.scss',
})
export class PriceDisplayComponent {
  readonly price = input.required<number>();
  readonly showFees = input(true);
  readonly size = input<'sm' | 'md' | 'lg'>('md');

  readonly fees = computed(() => feesForVehiclePrice(this.price()));

  readonly feeNote = computed(() => {
    const { amountDueNow, deposit, serviceCharge } = this.fees();
    if (amountDueNow <= 0) {
      return null;
    }
    return `+ ${this.format(amountDueNow)} at checkout (${this.format(deposit)} deposit + ${this.format(serviceCharge)} service)`;
  });

  private format(value: number): string {
    return new Intl.NumberFormat('en-GB', {
      style: 'currency',
      currency: 'GBP',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  }
}

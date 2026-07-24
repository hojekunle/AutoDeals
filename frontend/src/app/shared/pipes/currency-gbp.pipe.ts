import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'currencyGbp', standalone: true })
export class CurrencyGbpPipe implements PipeTransform {
  transform(value: number | string | null | undefined, digits = 0): string {
    const num = Number(value ?? 0);
    return new Intl.NumberFormat('en-GB', {
      style: 'currency',
      currency: 'GBP',
      minimumFractionDigits: digits,
      maximumFractionDigits: digits,
    }).format(num);
  }
}

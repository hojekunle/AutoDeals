import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'mileage', standalone: true })
export class MileagePipe implements PipeTransform {
  transform(value: number | string | null | undefined): string {
    const num = Number(value ?? 0);
    return `${new Intl.NumberFormat('en-GB').format(num)} miles`;
  }
}

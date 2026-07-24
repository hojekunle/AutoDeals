import { Component } from '@angular/core';
import { OrderListComponent } from '../../orders/order-list/order-list';

@Component({
  selector: 'app-portal-orders',
  standalone: true,
  imports: [OrderListComponent],
  template: `<app-order-list />`,
})
export class PortalOrdersComponent {}

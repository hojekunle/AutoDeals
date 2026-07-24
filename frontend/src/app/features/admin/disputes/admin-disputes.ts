import { DatePipe } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { AdminService } from '../../../core/services/admin.service';
import { CurrencyGbpPipe } from '../../../shared/pipes/currency-gbp.pipe';

@Component({
  selector: 'app-admin-disputes',
  standalone: true,
  imports: [MatButtonModule, MatChipsModule, DatePipe, CurrencyGbpPipe],
  templateUrl: './admin-disputes.html',
  styleUrl: './admin-disputes.scss',
})
export class AdminDisputesComponent implements OnInit {
  readonly admin = inject(AdminService);

  ngOnInit(): void {
    this.admin.loadDisputes();
  }

  resolve(id: string, resolution: 'RESOLVED_BUYER' | 'RESOLVED_SELLER'): void {
    this.admin.resolveDispute(id, resolution, 'Resolved by admin console').subscribe();
  }
}

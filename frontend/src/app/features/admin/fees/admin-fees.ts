import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { AdminService } from '../../../core/services/admin.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-admin-fees',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
  ],
  templateUrl: './admin-fees.html',
  styleUrl: './admin-fees.scss',
})
export class AdminFeesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly notify = inject(NotificationService);
  readonly admin = inject(AdminService);

  readonly form = this.fb.nonNullable.group({
    feePercent: [2.5, [Validators.required, Validators.min(0)]],
    minFee: [49, [Validators.required, Validators.min(0)]],
    maxFee: [499, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.admin.loadFees();
    queueMicrotask(() => {
      const fees = this.admin.fees();
      this.form.patchValue({
        feePercent: Number(fees.feePercent),
        minFee: Number(fees.minFee),
        maxFee: Number(fees.maxFee),
      });
    });
  }

  save(): void {
    if (this.form.invalid) return;
    this.admin.updateFees(this.form.getRawValue()).subscribe(() => {
      this.notify.success('Fee configuration saved');
    });
  }
}

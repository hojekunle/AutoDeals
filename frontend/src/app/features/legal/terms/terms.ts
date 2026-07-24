import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FEE_SCHEDULE_COPY } from '../../../shared/utils/fee-schedule';

@Component({
  selector: 'app-terms',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './terms.html',
  styleUrl: './terms.scss',
})
export class TermsComponent {
  readonly feeCopy = FEE_SCHEDULE_COPY;
}

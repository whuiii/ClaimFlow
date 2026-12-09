import {
  Component,
  input,
  computed
} from '@angular/core';

import {
  ClaimStatus
} from '../../core/models/claim.models';

@Component({

  selector: 'app-status-badge',

  standalone: true,

  template: `
    <span
      class="status-badge"
      [class]="status().toLowerCase()">

      <span class="dot"></span>

      {{ label() }}

    </span>
  `,

  styles: [`

    .status-badge {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 5px 10px;
      border-radius: 6px;
      font-size: 12px;
      font-weight: 600;
      white-space: nowrap;
    }

    .dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: currentColor;
    }

    .submitted {
      background: #e2e8f0;
      color: #475569;
    }

    .under_review {
      background: #dbeafe;
      color: #1d4ed8;
    }

    .info_required {
      background: #fef3c7;
      color: #92400e;
    }

    .approved {
      background: #dcfce7;
      color: #166534;
    }

    .rejected {
      background: #fee2e2;
      color: #b91c1c;
    }

    .settled {
      background: #ccfbf1;
      color: #115e59;
    }
  `]
})
export class StatusBadgeComponent {

  readonly status = input.required<ClaimStatus>();

  readonly label = computed(() => {

    const labels: Record<ClaimStatus, string> = {

      SUBMITTED: 'Submitted',

      UNDER_REVIEW: 'Under review',

      INFO_REQUIRED: 'Information required',

      APPROVED: 'Approved',

      REJECTED: 'Rejected',

      SETTLED: 'Settled'
    };

    return labels[this.status()];
  });
}
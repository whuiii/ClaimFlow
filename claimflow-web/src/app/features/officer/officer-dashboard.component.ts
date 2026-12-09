import {
  Component,
  inject,
  signal,
  computed,
  DestroyRef
} from '@angular/core';

import {
  CurrencyPipe,
  DecimalPipe
} from '@angular/common';

import { RouterLink } from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  forkJoin,
  finalize
} from 'rxjs';

import {
  DashboardSummary,
  OfficerWorkload,
  Liability
} from '../../core/models/dashboard.models';

import {
  DashboardApiService
} from '../../core/services/dashboard-api.service';

import {
  AuthService
} from '../../core/services/auth.service';

import {
  LoadingComponent
} from '../../shared/components/loading.component';

import {
  ErrorMessageComponent
} from '../../shared/components/error-message.component';

import {
  StatusBadgeComponent
} from '../../shared/components/status-badge.component';

import {
  getApiErrorMessage
} from '../../shared/utils/api-error';

import {
  ClaimStatus
} from '../../core/models/claim.models';


@Component({
  selector: 'app-officer-dashboard',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    DecimalPipe,
    LoadingComponent,
    ErrorMessageComponent,
    StatusBadgeComponent
  ],

  templateUrl: './officer-dashboard.component.html'
})
export class OfficerDashboardComponent {

  readonly auth = inject(AuthService);

  private readonly dashboardApi =
    inject(DashboardApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly summary =
    signal<DashboardSummary | null>(null);

  readonly workload =
    signal<OfficerWorkload[]>([]);

  readonly liabilities =
    signal<Liability[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');


  readonly myWorkload = computed(() => {

    return this.workload().find(
      officer => officer.currentUser
    ) ?? null;
  });


  readonly statuses: ClaimStatus[] = [

    'SUBMITTED',

    'UNDER_REVIEW',

    'INFO_REQUIRED',

    'APPROVED',

    'REJECTED',

    'SETTLED'
  ];


  constructor() {

    this.loadDashboard();
  }


  loadDashboard(): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    forkJoin({

      summary: this.dashboardApi.getSummary(),

      workload: this.dashboardApi.getWorkload(),

      liabilities: this.dashboardApi.getLiability()

    }).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.summary.set(result.summary);

        this.workload.set(result.workload);

        this.liabilities.set(result.liabilities);
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  statusPercentage(status: ClaimStatus): number {

    const summary = this.summary();

    if (!summary || summary.totalClaims === 0) {

      return 0;
    }

    return (
      summary.claimsByStatus[status]
      / summary.totalClaims
    ) * 100;
  }
}
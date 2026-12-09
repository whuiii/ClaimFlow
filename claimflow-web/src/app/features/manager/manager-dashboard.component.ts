import {
  Component,
  inject,
  signal,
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
  ClaimStatus
} from '../../core/models/claim.models';

import {
  DashboardApiService
} from '../../core/services/dashboard-api.service';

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
  MarketFilterComponent
} from '../../shared/components/market-filter.component';

import {
  getApiErrorMessage
} from '../../shared/utils/api-error';


@Component({
  selector: 'app-manager-dashboard',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    DecimalPipe,
    LoadingComponent,
    ErrorMessageComponent,
    StatusBadgeComponent,
    MarketFilterComponent
  ],

  templateUrl: './manager-dashboard.component.html'
})
export class ManagerDashboardComponent {

  private readonly dashboardApi =
    inject(DashboardApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly selectedMarket = signal('');

  readonly summary =
    signal<DashboardSummary | null>(null);

  readonly workload =
    signal<OfficerWorkload[]>([]);

  readonly liabilities =
    signal<Liability[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');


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


  setMarket(market: string): void {

    if (this.loading()) {

      return;
    }

    this.selectedMarket.set(market);

    this.loadDashboard();
  }


  loadDashboard(): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    const market =
      this.selectedMarket() || undefined;


    forkJoin({

      summary:
        this.dashboardApi.getSummary(market),

      workload:
        this.dashboardApi.getWorkload(market),

      liabilities:
        this.dashboardApi.getLiability(market)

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

      (summary.claimsByStatus[status] ?? 0)

      / summary.totalClaims

    ) * 100;
  }


  workloadPercentage(activeClaims: number): number {

    const maximum = Math.max(

      1,

      ...this.workload().map(
        officer => officer.activeClaims
      )
    );

    return (activeClaims / maximum) * 100;
  }
}
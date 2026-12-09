import {
  Component,
  inject,
  signal,
  computed,
  DestroyRef
} from '@angular/core';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import { finalize } from 'rxjs';

import {
  OfficerWorkload
} from '../../core/models/dashboard.models';

import {
  DashboardApiService
} from '../../core/services/dashboard-api.service';

import {
  MarketFilterComponent
} from '../../shared/components/market-filter.component';

import {
  LoadingComponent
} from '../../shared/components/loading.component';

import {
  ErrorMessageComponent
} from '../../shared/components/error-message.component';

import {
  getApiErrorMessage
} from '../../shared/utils/api-error';


@Component({

  selector: 'app-officer-workload',

  standalone: true,

  imports: [
    MarketFilterComponent,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './officer-workload.component.html'
})
export class OfficerWorkloadComponent {

  private readonly dashboardApi =
    inject(DashboardApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly selectedMarket = signal('');

  readonly officers =
    signal<OfficerWorkload[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');


  readonly totalOfficers = computed(() =>

    this.officers().length
  );


  readonly totalAssigned = computed(() =>

    this.officers().reduce(

      (total, officer) =>
        total + officer.totalAssigned,

      0
    )
  );


  readonly totalActive = computed(() =>

    this.officers().reduce(

      (total, officer) =>
        total + officer.activeClaims,

      0
    )
  );


  readonly totalClosed = computed(() =>

    this.officers().reduce(

      (total, officer) =>
        total + officer.closedClaims,

      0
    )
  );


  constructor() {

    this.loadWorkload();
  }


  setMarket(market: string): void {

    if (this.loading()) {

      return;
    }

    this.selectedMarket.set(market);

    this.loadWorkload();
  }


  loadWorkload(): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    this.dashboardApi.getWorkload(

      this.selectedMarket() || undefined

    ).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.officers.set(result);
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }
}
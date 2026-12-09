import {
  Component,
  inject,
  signal,
  DestroyRef
} from '@angular/core';

import { CurrencyPipe } from '@angular/common';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import { finalize } from 'rxjs';

import {
  Liability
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

  selector: 'app-liability',

  standalone: true,

  imports: [
    CurrencyPipe,
    MarketFilterComponent,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './liability.component.html'
})
export class LiabilityComponent {

  private readonly dashboardApi =
    inject(DashboardApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly selectedMarket = signal('');

  readonly liabilities =
    signal<Liability[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');


  constructor() {

    this.loadLiability();
  }


  setMarket(market: string): void {

    if (this.loading()) {

      return;
    }

    this.selectedMarket.set(market);

    this.loadLiability();
  }


  loadLiability(): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    this.dashboardApi.getLiability(

      this.selectedMarket() || undefined

    ).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.liabilities.set(result);
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  estimatedPercentage(item: Liability): number {

    if (item.totalOutstanding <= 0) {

      return 0;
    }

    return Math.max(

      0,

      Math.min(

        100,

        item.estimatedOutstanding
          / item.totalOutstanding
          * 100
      )
    );
  }


  approvedPercentage(item: Liability): number {

    if (item.totalOutstanding <= 0) {

      return 0;
    }

    return Math.max(

      0,

      Math.min(

        100,

        item.approvedOutstanding
          / item.totalOutstanding
          * 100
      )
    );
  }
}
import {
  Component,
  inject,
  signal,
  DestroyRef
} from '@angular/core';

import {
  CurrencyPipe
} from '@angular/common';

import { RouterLink } from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import { finalize } from 'rxjs';

import {
  Claim
} from '../../core/models/claim.models';

import {
  ClaimApiService
} from '../../core/services/claim-api.service';

import {
  StatusBadgeComponent
} from '../../shared/components/status-badge.component';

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
  selector: 'app-claim-list',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    StatusBadgeComponent,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './claim-list.component.html'
})
export class ClaimListComponent {

  private readonly claimApi =
    inject(ClaimApiService);

  private readonly destroyRef =
    inject(DestroyRef);

  readonly claims = signal<Claim[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');

  readonly page = signal(0);

  readonly pageSize = 10;

  readonly totalPages = signal(0);

  readonly totalElements = signal(0);


  constructor() {

    this.loadClaims();
  }


  loadClaims(page = this.page()): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    this.claimApi.getMyClaims(
      page,
      this.pageSize
    ).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.claims.set(result.content);

        this.page.set(result.page);

        this.totalPages.set(result.totalPages);

        this.totalElements.set(
          result.totalElements
        );
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  previousPage(): void {

    if (this.page() > 0) {

      this.loadClaims(this.page() - 1);
    }
  }


  nextPage(): void {

    if (
      this.page() + 1 < this.totalPages()
    ) {

      this.loadClaims(this.page() + 1);
    }
  }
}
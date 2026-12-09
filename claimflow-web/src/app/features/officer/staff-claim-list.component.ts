import {
  Component,
  inject,
  signal,
  DestroyRef,
  OnInit
} from '@angular/core';

import { CurrencyPipe } from '@angular/common';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import { finalize } from 'rxjs';

import {
  Claim,
  ClaimStatus
} from '../../core/models/claim.models';

import {
  AuthService
} from '../../core/services/auth.service';

import {
  ClaimApiService
} from '../../core/services/claim-api.service';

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


type ListMode =
  | 'QUEUE'
  | 'ASSIGNED'
  | 'ALL';


@Component({
  selector: 'app-staff-claim-list',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    LoadingComponent,
    ErrorMessageComponent,
    StatusBadgeComponent
  ],

  templateUrl: './staff-claim-list.component.html'
})
export class StaffClaimListComponent implements OnInit {

  readonly auth = inject(AuthService);

  private readonly route = inject(ActivatedRoute);

  private readonly claimApi =
    inject(ClaimApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly mode = signal<ListMode>('QUEUE');

  readonly claims = signal<Claim[]>([]);

  readonly loading = signal(false);

  readonly error = signal('');

  readonly page = signal(0);

  readonly totalPages = signal(0);

  readonly totalElements = signal(0);

  readonly selectedMarket = signal('');

  readonly selectedStatus =
    signal<ClaimStatus | ''>('');


  readonly statuses: ClaimStatus[] = [

    'SUBMITTED',

    'UNDER_REVIEW',

    'INFO_REQUIRED',

    'APPROVED',

    'REJECTED',

    'SETTLED'
  ];


  ngOnInit(): void {

    this.mode.set(

      this.route.snapshot?.data?.['mode']
        ?? 'QUEUE'

    );

    this.loadClaims();
  }


  title(): string {

    switch (this.mode()) {

      case 'QUEUE':
        return 'Claim queue';

      case 'ASSIGNED':
        return 'My assignments';

      case 'ALL':
        return 'All claims';
    }
  }


  description(): string {

    switch (this.mode()) {

      case 'QUEUE':
        return 'View available claims in your market.';

      case 'ASSIGNED':
        return 'Manage claims assigned to you.';

      case 'ALL':
        return 'Review claims across insurance markets.';
    }
  }


  loadClaims(page = this.page()): void {

    if (this.loading()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');


    this.claimApi.getStaffClaims({

      unassignedOnly: this.mode() === 'QUEUE',

      assignedToMe: this.mode() === 'ASSIGNED',

      status: this.mode() === 'ALL'
        ? this.selectedStatus() || undefined
        : undefined,

      market: this.mode() === 'ALL'
        ? this.selectedMarket() || undefined
        : undefined,

      page,

      size: 10

    }).pipe(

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


  setMarket(value: string): void {

    this.selectedMarket.set(value);

    this.loadClaims(0);
  }


  setStatus(value: string): void {

    this.selectedStatus.set(
      value as ClaimStatus | ''
    );

    this.loadClaims(0);
  }


  previousPage(): void {

    if (this.page() > 0) {

      this.loadClaims(this.page() - 1);
    }
  }


  nextPage(): void {

    if (this.page() + 1 < this.totalPages()) {

      this.loadClaims(this.page() + 1);
    }
  }


  detailLink(claimId: string): string[] {

    if (this.auth.currentUser()?.role === 'MANAGER') {

      return ['/manager/claims', claimId];
    }

    return ['/officer/claims', claimId];
  }
}
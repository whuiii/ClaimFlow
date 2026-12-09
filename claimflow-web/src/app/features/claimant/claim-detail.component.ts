import {
  Component,
  inject,
  signal,
  DestroyRef,
  OnInit
} from '@angular/core';

import {
  CurrencyPipe,
  DatePipe
} from '@angular/common';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  forkJoin,
  finalize
} from 'rxjs';

import {
  Claim,
  ClaimHistory,
  ClaimMessage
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

  selector: 'app-claim-detail',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    StatusBadgeComponent,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './claim-detail.component.html'
})
export class ClaimDetailComponent implements OnInit {

  private readonly route =
    inject(ActivatedRoute);

  private readonly claimApi =
    inject(ClaimApiService);

  private readonly fb = inject(FormBuilder);

  private readonly destroyRef =
    inject(DestroyRef);


  private claimId = '';


  readonly claim =
    signal<Claim | null>(null);

  readonly history =
    signal<ClaimHistory[]>([]);

  readonly messages =
    signal<ClaimMessage[]>([]);


  readonly loading = signal(false);

  readonly error = signal('');

  readonly actionError = signal('');

  readonly success = signal('');

  readonly responding = signal(false);


  readonly responseForm =
    this.fb.nonNullable.group({

      message: [
        '',
        [
          Validators.required,
          Validators.maxLength(3000)
        ]
      ]
    });


  ngOnInit(): void {

    this.claimId =
      this.route.snapshot?.paramMap.get('id')
        ?? '';

    if (!this.claimId) {

      this.error.set(
        'Invalid claim identifier.'
      );

      return;
    }

    this.loadClaim();
  }


  // ============================================
  // LOAD CLAIM DETAILS
  // ============================================

  loadClaim(): void {

    if (
      !this.claimId ||
      this.loading()
    ) {

      return;
    }

    this.loading.set(true);

    this.error.set('');

    forkJoin({

      claim: this.claimApi.getClaim(
        this.claimId
      ),

      history: this.claimApi.getClaimHistory(
        this.claimId
      ),

      messages: this.claimApi.getMessages(
        this.claimId
      )

    }).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.claim.set(result.claim);

        this.history.set(result.history);

        this.messages.set(result.messages);
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  // ============================================
  // RESPOND TO OFFICER
  // ============================================

  respond(): void {

    if (
      this.responding() ||
      this.claim()?.status !== 'INFO_REQUIRED'
    ) {

      return;
    }

    this.actionError.set('');

    this.success.set('');

    if (this.responseForm.invalid) {

      this.responseForm.markAllAsTouched();

      return;
    }

    const message =
      this.responseForm.getRawValue().message.trim();

    if (!message) {

      this.actionError.set(
        'Please enter your response.'
      );

      return;
    }

    this.responding.set(true);

    this.claimApi.respondInformation(

      this.claimId,

      { message }

    ).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.responding.set(false))

    ).subscribe({

      next: claim => {

        this.claim.set(claim);

        this.responseForm.reset();

        this.success.set(
          'Your response was submitted successfully.'
        );

        this.loadClaim();
      },

      error: error => {

        this.actionError.set(
          getApiErrorMessage(error)
        );

        // Reload current state before another attempt.

        this.loadClaim();
      }
    });
  }


  displayTimezone(market: string): string {

    switch (market) {

      case 'MY':

      case 'SG':
        return '+0800';

      default:
        return '+0000';
    }
  }
}
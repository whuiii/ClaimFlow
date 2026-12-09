import {
  Component,
  inject,
  signal,
  computed,
  DestroyRef
} from '@angular/core';

import { CurrencyPipe } from '@angular/common';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  Router,
  RouterLink
} from '@angular/router';

import {
  HttpErrorResponse
} from '@angular/common/http';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  finalize,
  timeout
} from 'rxjs';

import {
  Policy,
  CreateClaimRequest
} from '../../core/models/claim.models';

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
  getApiErrorMessage
} from '../../shared/utils/api-error';


interface PendingSubmission {

  key: string;

  request: CreateClaimRequest;
}


@Component({
  selector: 'app-submit-claim',

  standalone: true,

  imports: [
    ReactiveFormsModule,
    RouterLink,
    CurrencyPipe,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './submit-claim.component.html'
})
export class SubmitClaimComponent {

  private readonly fb = inject(FormBuilder);

  private readonly router = inject(Router);

  private readonly claimApi =
    inject(ClaimApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly policies = signal<Policy[]>([]);

  readonly loadingPolicies = signal(false);

  readonly policyError = signal('');

  readonly submitting = signal(false);

  readonly error = signal('');

  readonly selectedPolicyId = signal('');

  readonly pending =
    signal<PendingSubmission | null>(null);


  readonly form = this.fb.nonNullable.group({

    policyId: [
      '',
      Validators.required
    ],

    incidentDate: [
      '',
      Validators.required
    ],

    description: [
      '',
      [
        Validators.required,
        Validators.maxLength(3000)
      ]
    ],

    claimedAmount: [
      null as number | null,
      [
        Validators.required,
        Validators.min(0.01),
        Validators.max(9999999999999.99)
      ]
    ]
  });


  readonly selectedPolicy = computed(() => {

    return this.policies().find(
      policy => policy.id === this.selectedPolicyId()
    ) ?? null;
  });


  constructor() {

    this.form.controls.policyId.valueChanges.pipe(

      takeUntilDestroyed(this.destroyRef)

    ).subscribe(id => {

      this.selectedPolicyId.set(id);
    });

    this.loadPolicies();
  }


  // ============================================
  // LOAD POLICIES
  // ============================================

  loadPolicies(): void {

    this.loadingPolicies.set(true);

    this.policyError.set('');

    this.claimApi.getMyPolicies().pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() =>
        this.loadingPolicies.set(false)
      )

    ).subscribe({

      next: policies => {

        this.policies.set(
          policies.filter(policy => policy.active)
        );
      },

      error: error => {

        this.policyError.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  // ============================================
  // MARKET DATE
  // ============================================

  marketToday(market: string): string {

    const zones: Record<string, string> = {

      MY: 'Asia/Kuala_Lumpur',

      SG: 'Asia/Singapore'
    };

    const parts = new Intl.DateTimeFormat(

      'en-GB',

      {
        timeZone: zones[market] ?? 'UTC',

        year: 'numeric',

        month: '2-digit',

        day: '2-digit'
      }

    ).formatToParts(new Date());

    const part = (type: string) =>

      parts.find(value => value.type === type)
        ?.value ?? '';

    return `${part('year')}-${part('month')}-${part('day')}`;
  }


  // ============================================
  // CREATE SUBMISSION
  // ============================================

  submit(): void {

    if (
      this.submitting() ||
      this.pending()
    ) {

      return;
    }

    this.error.set('');

    if (this.form.invalid) {

      this.form.markAllAsTouched();

      return;
    }

    const values = this.form.getRawValue();

    const policy = this.selectedPolicy();

    const amount = values.claimedAmount;

    if (!policy || amount === null) {

      this.error.set(
        'Please select a policy and enter a valid amount.'
      );

      return;
    }

    if (!values.description.trim()) {

      this.error.set(
        'Please enter an incident description.'
      );

      return;
    }

    if (
      !Number.isFinite(amount) ||
      !Number.isSafeInteger(Math.round(amount * 100)) ||
      !/^\d+(\.\d{1,2})?$/.test(String(amount))
    ) {

      this.error.set(
        'Please enter a valid amount with up to two decimal places.'
      );

      return;
    }

    if (
      values.incidentDate < policy.startDate ||
      values.incidentDate > policy.endDate
    ) {

      this.error.set(
        'The incident date must be within the policy coverage period.'
      );

      return;
    }

    if (
      values.incidentDate > this.marketToday(policy.market)
    ) {

      this.error.set(
        'The incident date cannot be in the future.'
      );

      return;
    }


    const submission: PendingSubmission = {

      key: crypto.randomUUID(),

      request: {

        policyId: values.policyId,

        incidentDate: values.incidentDate,

        description: values.description.trim(),

        claimedAmount: amount
      }
    };

    this.pending.set(submission);

    this.form.disable({
      emitEvent: false
    });

    this.sendSubmission(submission);
  }


  // ============================================
  // RETRY SAME REQUEST
  // ============================================

  retrySubmission(): void {

    const submission = this.pending();

    if (
      !submission ||
      this.submitting()
    ) {

      return;
    }

    this.sendSubmission(submission);
  }


  // ============================================
  // SEND HTTP REQUEST
  // ============================================

  private sendSubmission(
    submission: PendingSubmission
  ): void {

    this.submitting.set(true);

    this.error.set('');

    this.claimApi.createClaim(

      submission.request,

      submission.key

    ).pipe(

      timeout(20000),

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.submitting.set(false))

    ).subscribe({

      next: claim => {

        this.pending.set(null);

        void this.router.navigate([
          '/claimant/claims',
          claim.id
        ]);
      },

      error: error => {

        if (
          error instanceof HttpErrorResponse &&
          [400, 403, 404, 422].includes(error.status)
        ) {

          // Request rejected. Allow correction.

          this.pending.set(null);

          this.form.enable({
            emitEvent: false
          });

          this.error.set(
            getApiErrorMessage(error)
          );

        } else if (
          error instanceof HttpErrorResponse &&
          error.status === 409
        ) {

          this.error.set(
            'Submission conflict. Check your existing claims before creating another submission.'
          );

        } else {

          // Outcome may be uncertain.
          // Retain original request and key.

          this.error.set(
            'The submission result could not be confirmed. Retry the same submission to avoid creating a duplicate claim.'
          );
        }
      }
    });
  }
}
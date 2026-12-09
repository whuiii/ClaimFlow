import {
  Component,
  inject,
  signal,
  computed,
  DestroyRef,
  OnInit
} from '@angular/core';

import {
  CurrencyPipe,
  DatePipe
} from '@angular/common';

import { FormsModule } from '@angular/forms';

import {
  ActivatedRoute,
  RouterLink
} from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  forkJoin,
  finalize,
  Observable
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
  AuthService
} from '../../core/services/auth.service';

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


type ClaimAction =
  | 'ASSESS'
  | 'REQUEST_INFO'
  | 'APPROVE'
  | 'REJECT'
  | 'SETTLE';


@Component({

  selector: 'app-staff-claim-detail',

  standalone: true,

  imports: [
    RouterLink,
    CurrencyPipe,
    DatePipe,
    FormsModule,
    StatusBadgeComponent,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './staff-claim-detail.component.html'
})
export class StaffClaimDetailComponent implements OnInit {

  readonly auth = inject(AuthService);

  private readonly route =
    inject(ActivatedRoute);

  private readonly claimApi =
    inject(ClaimApiService);

  private readonly destroyRef =
    inject(DestroyRef);


  private claimId = '';


  readonly claim = signal<Claim | null>(null);

  readonly history =
    signal<ClaimHistory[]>([]);

  readonly messages =
    signal<ClaimMessage[]>([]);

  readonly loading = signal(false);

  readonly busy = signal(false);

  readonly error = signal('');

  readonly actionError = signal('');

  readonly success = signal('');

  readonly selectedAction =
    signal<ClaimAction | null>(null);


  amount: number | null = null;

  remarks = '';


  // ============================================
  // ROLE AND OWNERSHIP CHECKS
  // ============================================

  readonly isOfficer = computed(() =>

    this.auth.currentUser()?.role === 'OFFICER'

  );


  readonly isAssignedOfficer = computed(() => {

    const user = this.auth.currentUser();

    const claim = this.claim();

    return !!user
      && !!claim
      && user.role === 'OFFICER'
      && user.market === claim.market
      && user.id === claim.assignedOfficerId;
  });


  readonly canAssign = computed(() => {

    const claim = this.claim();

    const user = this.auth.currentUser();

    return !!claim
      && !!user
      && user.role === 'OFFICER'
      && user.market === claim.market
      && claim.status === 'SUBMITTED'
      && claim.assignedOfficerId === null;
  });


  readonly canAssess = computed(() =>

    this.isAssignedOfficer()
      && this.claim()?.status === 'UNDER_REVIEW'

  );


  readonly canSettle = computed(() =>

    this.isAssignedOfficer()
      && this.claim()?.status === 'APPROVED'

  );


  readonly backPath = computed(() => {

    if (this.auth.currentUser()?.role === 'MANAGER') {

      return '/manager/claims';
    }

    return this.isAssignedOfficer()
      ? '/officer/assignments'
      : '/officer/queue';
  });


  // ============================================
  // INITIALISATION
  // ============================================

  ngOnInit(): void {

    this.claimId =
      this.route.snapshot?.paramMap.get('id')
        ?? '';

    if (!this.claimId) {

      this.error.set('Invalid claim identifier.');

      return;
    }

    this.loadClaim();
  }


  // ============================================
  // RETRIEVE DETAILS
  // ============================================

  loadClaim(): void {

    if (!this.claimId || this.loading()) {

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
  // ASSIGN CLAIM
  // ============================================

  assign(): void {

    if (
      !this.canAssign() ||
      this.busy() ||
      this.loading()
    ) {

      return;
    }

    this.executeAction(

      this.claimApi.assignClaim(this.claimId),

      'Claim assigned to you successfully.'
    );
  }


  // ============================================
  // OPEN ACTION FORM
  // ============================================

  openAction(action: ClaimAction): void {

    if (this.busy() || this.loading()) {

      return;
    }

    if (
      action === 'SETTLE'
        ? !this.canSettle()
        : !this.canAssess()
    ) {

      return;
    }

    this.actionError.set('');

    this.success.set('');

    this.selectedAction.set(action);

    this.remarks = '';

    const claim = this.claim();

    if (
      action === 'ASSESS' ||
      action === 'APPROVE'
    ) {

      this.amount =
        claim?.estimatedLiability ?? null;

    } else {

      this.amount = null;
    }
  }


  cancelAction(): void {

    if (this.busy()) {

      return;
    }

    this.selectedAction.set(null);

    this.actionError.set('');

    this.amount = null;

    this.remarks = '';
  }


  actionTitle(): string {

    switch (this.selectedAction()) {

      case 'ASSESS':
        return 'Update assessment';

      case 'REQUEST_INFO':
        return 'Request additional information';

      case 'APPROVE':
        return 'Approve claim';

      case 'REJECT':
        return 'Reject claim';

      case 'SETTLE':
        return 'Record settlement';

      default:
        return '';
    }
  }


  // ============================================
  // VALIDATE AND EXECUTE ACTION
  // ============================================

  submitAction(): void {

    if (this.busy() || this.loading()) {

      return;
    }

    const action = this.selectedAction();

    const claim = this.claim();

    if (!claim || !action) {

      return;
    }

    this.actionError.set('');

    if (
      action === 'SETTLE'
        ? !this.canSettle()
        : !this.canAssess()
    ) {

      this.actionError.set(
        'This action is no longer available.'
      );

      return;
    }


    const remarks = this.remarks.trim();

    const maximumLength =
      action === 'REQUEST_INFO'
        ? 3000
        : 2000;


    if (
      action !== 'SETTLE' &&
      (!remarks || remarks.length > maximumLength)
    ) {

      this.actionError.set(

        `Please enter the required information, up to ${maximumLength} characters.`

      );

      return;
    }


    if (
      action === 'ASSESS' ||
      action === 'APPROVE'
    ) {

      const amount = this.amount;

      const minimum =
        action === 'ASSESS' ? 0 : 0.01;

      if (
        amount === null ||
        !Number.isFinite(amount) ||
        amount < minimum ||
        amount > 9999999999999.99 ||
        !Number.isSafeInteger(
          Math.round(amount * 100)
        ) ||
        !/^\d+(\.\d{1,2})?$/.test(String(amount))
      ) {

        this.actionError.set(

          'Please enter a valid amount with up to two decimal places.'

        );

        return;
      }

      if (amount > claim.claimedAmount) {

        this.actionError.set(

          'The amount cannot exceed the claimed amount.'

        );

        return;
      }
    }


    switch (action) {

      case 'ASSESS':

        this.executeAction(

          this.claimApi.updateAssessment(
            this.claimId,
            {
              estimatedLiability: this.amount!,
              remarks
            }
          ),

          'Assessment updated successfully.'
        );

        break;


      case 'REQUEST_INFO':

        this.executeAction(

          this.claimApi.requestInformation(
            this.claimId,
            {
              message: remarks
            }
          ),

          'Additional information requested.'
        );

        break;


      case 'APPROVE':

        this.executeAction(

          this.claimApi.approveClaim(
            this.claimId,
            {
              approvedAmount: this.amount!,
              remarks
            }
          ),

          'Claim approved successfully.'
        );

        break;


      case 'REJECT':

        this.executeAction(

          this.claimApi.rejectClaim(
            this.claimId,
            {
              reason: remarks
            }
          ),

          'Claim rejected successfully.'
        );

        break;


      case 'SETTLE':

        this.executeAction(

          this.claimApi.settleClaim(
            this.claimId
          ),

          'Claim settlement recorded.'
        );

        break;
    }
  }


  // ============================================
  // COMMON MUTATION HANDLER
  // ============================================

  private executeAction(

    request: Observable<Claim>,

    successMessage: string

  ): void {

    if (this.busy()) {

      return;
    }

    this.busy.set(true);

    this.actionError.set('');

    this.success.set('');


    request.pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.busy.set(false))

    ).subscribe({

      next: updatedClaim => {

        this.claim.set(updatedClaim);

        this.selectedAction.set(null);

        this.amount = null;

        this.remarks = '';

        this.success.set(successMessage);

        this.loadClaim();
      },

      error: error => {

        this.selectedAction.set(null);

        this.actionError.set(

          getApiErrorMessage(error)

        );

        // Refresh authoritative state before
        // allowing another lifecycle operation.

        this.loadClaim();
      }
    });
  }


  displayTimezone(market: string): string {

    return ['MY', 'SG'].includes(market)

      ? '+0800'

      : '+0000';
  }
}
import {
  Component,
  inject,
  signal,
  DestroyRef
} from '@angular/core';

import { DatePipe } from '@angular/common';

import { RouterLink } from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  forkJoin,
  finalize
} from 'rxjs';

import {
  ClaimNotification
} from '../../core/models/notification.models';

import {
  NotificationApiService
} from '../../core/services/notification-api.service';

import {
  NotificationStateService
} from '../../core/services/notification-state.service';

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
  getApiErrorMessage
} from '../../shared/utils/api-error';


@Component({

  selector: 'app-notification-list',

  standalone: true,

  imports: [
    DatePipe,
    RouterLink,
    LoadingComponent,
    ErrorMessageComponent
  ],

  templateUrl: './notification-list.component.html',

  styleUrl: './notification-list.component.scss'
})
export class NotificationListComponent {

  private readonly notificationApi =
    inject(NotificationApiService);

  private readonly notificationState =
    inject(NotificationStateService);

  private readonly auth =
    inject(AuthService);

  private readonly destroyRef =
    inject(DestroyRef);


  readonly notifications =
    signal<ClaimNotification[]>([]);

  readonly unreadCount =
    signal<number | null>(null);

  readonly loading = signal(false);

  readonly error = signal('');

  readonly actionError = signal('');

  readonly markingId =
    signal<string | null>(null);

  readonly page = signal(0);

  readonly totalPages = signal(0);

  readonly totalElements = signal(0);

  readonly pageSize = 10;


  constructor() {

    this.loadNotifications();
  }


  // ============================================
  // RETRIEVE NOTIFICATIONS
  // ============================================

  loadNotifications(page = this.page()): void {

    if (this.loading() || this.markingId()) {

      return;
    }

    this.loading.set(true);

    this.error.set('');


    forkJoin({

      notifications:
        this.notificationApi.getMyNotifications(
          page,
          this.pageSize
        ),

      unread:
        this.notificationApi.getUnreadCount()

    }).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: result => {

        this.notifications.set(
          result.notifications.content
        );

        this.page.set(
          result.notifications.page
        );

        this.totalPages.set(
          result.notifications.totalPages
        );

        this.totalElements.set(
          result.notifications.totalElements
        );

        this.unreadCount.set(
          result.unread.unreadCount
        );

        this.notificationState.requestRefresh();
      },

      error: error => {

        this.error.set(
          getApiErrorMessage(error)
        );
      }
    });
  }


  // ============================================
  // MARK NOTIFICATION AS READ
  // ============================================

  markAsRead(notification: ClaimNotification): void {

    if (
      notification.read ||
      this.markingId() ||
      this.loading()
    ) {

      return;
    }

    this.markingId.set(notification.id);

    this.actionError.set('');


    this.notificationApi.markAsRead(

      notification.id

    ).pipe(

      takeUntilDestroyed(this.destroyRef),

      finalize(() => this.markingId.set(null))

    ).subscribe({

      next: updated => {

        this.notifications.update(items =>

          items.map(item =>

            item.id === updated.id
              ? updated
              : item
          )
        );

        this.notificationState.requestRefresh();

        this.refreshUnreadCount();
      },

      error: error => {

        this.actionError.set(
          getApiErrorMessage(error)
        );

        this.notificationState.requestRefresh();

        this.refreshUnreadCount();
      }
    });
  }


  // ============================================
  // REFRESH UNREAD COUNT
  // ============================================

  private refreshUnreadCount(): void {

    this.notificationApi.getUnreadCount().pipe(

      takeUntilDestroyed(this.destroyRef)

    ).subscribe({

      next: result => {

        this.unreadCount.set(
          result.unreadCount
        );
      },

      error: () => {

        this.unreadCount.set(null);
      }
    });
  }


  // ============================================
  // ROLE-BASED CLAIM NAVIGATION
  // ============================================

  claimLink(claimId: string): string[] {

    const role = this.auth.currentUser()?.role;

    switch (role) {

      case 'CLAIMANT':

        return [
          '/claimant/claims',
          claimId
        ];

      case 'OFFICER':

        return [
          '/officer/claims',
          claimId
        ];

      case 'MANAGER':

        return [
          '/manager/claims',
          claimId
        ];

      default:

        return ['/login'];
    }
  }


  // ============================================
  // PAGINATION
  // ============================================

  previousPage(): void {

    if (this.page() > 0) {

      this.loadNotifications(
        this.page() - 1
      );
    }
  }


  nextPage(): void {

    if (this.page() + 1 < this.totalPages()) {

      this.loadNotifications(
        this.page() + 1
      );
    }
  }
}
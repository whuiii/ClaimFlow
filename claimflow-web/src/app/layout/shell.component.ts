import {
  Component,
  inject,
  signal,
  computed,
  DestroyRef
} from '@angular/core';

import {
  Router,
  RouterOutlet,
  RouterLink,
  RouterLinkActive,
  NavigationEnd,
  ActivatedRoute
} from '@angular/router';

import {
  takeUntilDestroyed
} from '@angular/core/rxjs-interop';

import {
  timer,
  merge,
  filter,
  switchMap,
  catchError,
  EMPTY
} from 'rxjs';

import {
  AuthService
} from '../core/services/auth.service';

import {
  NotificationApiService
} from '../core/services/notification-api.service';

import {
  Role
} from '../core/models/claim.models';

import {
  NotificationStateService
} from '../core/services/notification-state.service';


interface NavigationItem {

  label: string;

  icon: string;

  path: string;

  exact?: boolean;
}


@Component({

  selector: 'app-shell',

  standalone: true,

  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],

  templateUrl: './shell.component.html',

  styleUrl: './shell.component.scss'
})
export class ShellComponent {

  readonly auth = inject(AuthService);

  private readonly router = inject(Router);

  private readonly route = inject(ActivatedRoute);

  private readonly notificationApi =
    inject(NotificationApiService);

  private readonly destroyRef =
    inject(DestroyRef);

    private readonly notificationState =
  inject(NotificationStateService);


  readonly sidebarOpen = signal(false);

  readonly unreadCount =
    signal<number | null>(null);

  readonly pageTitle = signal('Workspace');


  // ============================================
  // ROLE-BASED NAVIGATION
  // ============================================

  private readonly navigation:
    Record<Role, NavigationItem[]> = {

    CLAIMANT: [

      {
        label: 'My claims',
        icon: '▤',
        path: '/claimant/claims',
        exact: false
      },

      {
        label: 'Submit claim',
        icon: '+',
        path: '/claimant/submit',
        exact: true
      }
    ],

    OFFICER: [

      {
        label: 'Dashboard',
        icon: '▦',
        path: '/officer/dashboard',
        exact: true
      },

      {
        label: 'Claim queue',
        icon: '▤',
        path: '/officer/queue',
        exact: false
      },

      {
        label: 'My assignments',
        icon: '✓',
        path: '/officer/assignments',
        exact: false
      }
    ],

    MANAGER: [

      {
        label: 'Dashboard',
        icon: '▦',
        path: '/manager/dashboard',
        exact: true
      },

      {
        label: 'All claims',
        icon: '▤',
        path: '/manager/claims',
        exact: false
      },

      {
        label: 'Officer workload',
        icon: '◎',
        path: '/manager/workload',
        exact: true
      },

      {
        label: 'Outstanding liability',
        icon: '$',
        path: '/manager/liability',
        exact: true
      }
    ]
  };


  readonly navigationItems = computed(() => {

    const user = this.auth.currentUser();

    if (!user) {

      return [];
    }

    return this.navigation[user.role] ?? [];
  });


  // ============================================
  // USER INFORMATION
  // ============================================

  readonly initials = computed(() => {

    const name =
      this.auth.currentUser()?.name ?? '';

    return name
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map(word => word.charAt(0))
      .join('')
      .toUpperCase();
  });


  readonly roleLabel = computed(() => {

    const role = this.auth.currentUser()?.role;

    switch (role) {

      case 'CLAIMANT':
        return 'Claimant';

      case 'OFFICER':
        return 'Claims Officer';

      case 'MANAGER':
        return 'Manager';

      default:
        return '';
    }
  });


  readonly marketLabel = computed(() => {

    const user = this.auth.currentUser();

    if (!user) {

      return '';
    }

    if (user.role === 'MANAGER') {

      return 'All markets';
    }

    switch (user.market) {

      case 'MY':
        return 'Malaysia';

      case 'SG':
        return 'Singapore';

      default:
        return user.market;
    }
  });


  // ============================================
  // INITIALISATION
  // ============================================

  constructor() {


    this.router.events.pipe(

      filter(
        event => event instanceof NavigationEnd
      ),

      takeUntilDestroyed(this.destroyRef)

    ).subscribe(() => {

      this.updatePageTitle();

      this.sidebarOpen.set(false);
    });


    // Refresh notification count every 30 seconds.

    merge(

  timer(0, 30000),

  this.notificationState.refresh$

).pipe(

      switchMap(() => {

        if (!this.auth.isAuthenticated()) {

          return EMPTY;
        }

        return this.notificationApi
          .getUnreadCount()
          .pipe(

            catchError(() => {

              this.unreadCount.set(null);

              return EMPTY;
            })
          );
      }),

      takeUntilDestroyed(this.destroyRef)

    ).subscribe(result => {

      this.unreadCount.set(result.unreadCount);
    });
  }


  // ============================================
  // NAVIGATION
  // ============================================

  private updatePageTitle(): void {

    let activeRoute = this.route;

    while (activeRoute.firstChild) {

      activeRoute = activeRoute.firstChild;
    }

    this.pageTitle.set(

      activeRoute.snapshot.data['title']
        ?? 'Workspace'
    );
  }


  toggleSidebar(): void {

    this.sidebarOpen.update(value => !value);
  }


  closeSidebar(): void {

    this.sidebarOpen.set(false);
  }


  logout(): void {

    this.auth.logout();
  }
}
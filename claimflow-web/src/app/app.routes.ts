import { Routes } from '@angular/router';

import {
  authGuard
} from './core/guards/auth.guard';

import {
  roleGuard
} from './core/guards/role.guard';

import {
  LoginComponent
} from './features/auth/login.component';

import {
  ShellComponent
} from './layout/shell.component';

import {
  PlaceholderComponent
} from './shared/components/placeholder.component';


export const routes: Routes = [

  // ==========================================
  // PUBLIC ROUTES
  // ==========================================

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: 'login',
    component: LoginComponent
  },


  // ==========================================
  // PROTECTED WORKSPACE
  // ==========================================

  {
    path: '',
    component: ShellComponent,

    canActivate: [authGuard],

    children: [

      // ======================================
      // CLAIMANT
      // ======================================

      {
        path: 'claimant/claims',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['CLAIMANT'],
          title: 'My claims',
          description:
            'Track and manage your insurance claims.'
        }
      },

      {
        path: 'claimant/submit',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['CLAIMANT'],
          title: 'Submit claim',
          description:
            'Submit a new insurance claim.'
        }
      },


      // ======================================
      // OFFICER
      // ======================================

      {
        path: 'officer/dashboard',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['OFFICER'],
          title: 'Dashboard',
          description:
            'Monitor claims within your assigned market.'
        }
      },

      {
        path: 'officer/queue',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['OFFICER'],
          title: 'Claim queue',
          description:
            'Review available claims in your market.'
        }
      },

      {
        path: 'officer/assignments',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['OFFICER'],
          title: 'My assignments',
          description:
            'Manage claims assigned to you.'
        }
      },


      // ======================================
      // MANAGER
      // ======================================

      {
        path: 'manager/dashboard',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['MANAGER'],
          title: 'Management dashboard',
          description:
            'Monitor claim operations across markets.'
        }
      },

      {
        path: 'manager/claims',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['MANAGER'],
          title: 'All claims',
          description:
            'View insurance claims across markets.'
        }
      },

      {
        path: 'manager/workload',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['MANAGER'],
          title: 'Officer workload',
          description:
            'Monitor officer workload and performance.'
        }
      },

      {
        path: 'manager/liability',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: ['MANAGER'],
          title: 'Outstanding liability',
          description:
            'Monitor outstanding financial exposure.'
        }
      },


      // ======================================
      // SHARED NOTIFICATIONS
      // ======================================

      {
        path: 'notifications',

        component: PlaceholderComponent,

        canActivate: [roleGuard],

        data: {
          roles: [
            'CLAIMANT',
            'OFFICER',
            'MANAGER'
          ],

          title: 'Notifications',

          description:
            'View updates related to your claims.'
        }
      }
    ]
  },


  // ==========================================
  // FALLBACK
  // ==========================================

  {
    path: '**',
    redirectTo: 'login'
  }
];
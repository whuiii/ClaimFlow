import { Routes } from '@angular/router';

import {
  ClaimListComponent
} from './features/claimant/claim-list.component';

import {
  SubmitClaimComponent
} from './features/claimant/submit-claim.component';

import {
  ClaimDetailComponent
} from './features/claimant/claim-detail.component';

import {
  OfficerDashboardComponent
} from './features/officer/officer-dashboard.component';

import {
  StaffClaimListComponent
} from './features/officer/staff-claim-list.component';

import {
  StaffClaimDetailComponent
} from './features/officer/staff-claim-detail.component';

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

  component: ClaimListComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['CLAIMANT'],
    title: 'My claims'
  }
},

{
  path: 'claimant/submit',

  component: SubmitClaimComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['CLAIMANT'],
    title: 'Submit claim'
  }
},

{
  path: 'claimant/claims/:id',

  component: ClaimDetailComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['CLAIMANT'],
    title: 'Claim details'
  }
},


      // ======================================
      // OFFICER
      // ======================================



{
  path: 'officer/dashboard',

  component: OfficerDashboardComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['OFFICER'],
    title: 'Dashboard'
  }
},

{
  path: 'officer/queue',

  component: StaffClaimListComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['OFFICER'],
    title: 'Claim queue',
    mode: 'QUEUE'
  }
},

{
  path: 'officer/assignments',

  component: StaffClaimListComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['OFFICER'],
    title: 'My assignments',
    mode: 'ASSIGNED'
  }
},

{
  path: 'officer/claims/:id',

  component: StaffClaimDetailComponent,

  canActivate: [roleGuard],

  data: {
    roles: ['OFFICER'],
    title: 'Claim assessment'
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
import { Routes } from '@angular/router';

import { authGuard } from './core/guards/auth.guard';

import { roleGuard } from './core/guards/role.guard';

import { LoginComponent } from './features/auth/login.component';

import { WorkspaceComponent } from './shared/components/workspace.component';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: 'login',
    component: LoginComponent
  },

  {
    path: 'claimant/claims',
    component: WorkspaceComponent,

    canActivate: [
      authGuard,
      roleGuard
    ],

    data: {
      roles: ['CLAIMANT']
    }
  },

  {
    path: 'officer/dashboard',
    component: WorkspaceComponent,

    canActivate: [
      authGuard,
      roleGuard
    ],

    data: {
      roles: ['OFFICER']
    }
  },

  {
    path: 'manager/dashboard',
    component: WorkspaceComponent,

    canActivate: [
      authGuard,
      roleGuard
    ],

    data: {
      roles: ['MANAGER']
    }
  },

  {
    path: '**',
    redirectTo: 'login'
  }
];
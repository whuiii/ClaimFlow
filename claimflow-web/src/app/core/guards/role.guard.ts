import { inject } from '@angular/core';

import {
  CanActivateFn,
  Router
} from '@angular/router';

import { AuthService } from '../services/auth.service';

import { Role } from '../models/claim.models';

export const roleGuard: CanActivateFn = (route) => {

  const auth = inject(AuthService);

  const router = inject(Router);

  const user = auth.currentUser();

  if (!user) {

    return router.createUrlTree(['/login']);
  }

  const allowedRoles =
    (route.data['roles'] ?? []) as Role[];

  if (allowedRoles.includes(user.role)) {

    return true;
  }

  return router.createUrlTree([
    auth.homePath(user.role)
  ]);
};
import {
  Injectable,
  inject,
  signal,
  computed
} from '@angular/core';

import {
  HttpClient,
  HttpHeaders
} from '@angular/common/http';

import { Router } from '@angular/router';

import {
  Observable,
  switchMap,
  map,
  tap
} from 'rxjs';

import {
  AuthUser,
  Role
} from '../models/claim.models';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);

  private readonly router = inject(Router);

  private readonly userState =
    signal<AuthUser | null>(null);

  private authorizationHeader: string | null = null;

  readonly currentUser =
    this.userState.asReadonly();

  readonly isAuthenticated = computed(
    () => this.userState() !== null
  );


  // ============================================
  // LOGIN
  // ============================================

  login(
    email: string,
    password: string
  ): Observable<AuthUser> {

    this.clearAuthentication();

    const credentials = `${email.trim()}:${password}`;

    const bytes = new TextEncoder().encode(credentials);

    const encoded = btoa(
      Array.from(
        bytes,
        byte => String.fromCharCode(byte)
      ).join('')
    );

    const authorization = `Basic ${encoded}`;

    const headers = new HttpHeaders({
      Authorization: authorization
    });

    return this.http.get<AuthUser>(
      '/api/auth/me',
      { headers }
    ).pipe(

      switchMap(user =>
        this.http.get(
          '/api/auth/csrf',
          { headers }
        ).pipe(
          map(() => user)
        )
      ),

      tap(user => {

        this.authorizationHeader = authorization;

        this.userState.set(user);
      })
    );
  }


  // ============================================
  // AUTHENTICATION STATE
  // ============================================

  getAuthorizationHeader(): string | null {

    return this.authorizationHeader;
  }


  hasRole(roles: Role[]): boolean {

    const user = this.currentUser();

    return user !== null
      && roles.includes(user.role);
  }


  // ============================================
  // ROLE-BASED REDIRECTION
  // ============================================

  homePath(role: Role): string {

    switch (role) {

      case 'CLAIMANT':
        return '/claimant/claims';

      case 'OFFICER':
        return '/officer/dashboard';

      case 'MANAGER':
        return '/manager/dashboard';
    }
  }


  // ============================================
  // LOGOUT
  // ============================================

  clearAuthentication(): void {

    this.authorizationHeader = null;

    this.userState.set(null);
  }


  logout(): void {

    this.clearAuthentication();

    void this.router.navigate(['/login']);
  }
}
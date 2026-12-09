import {
  Component,
  inject
} from '@angular/core';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-workspace',
  standalone: true,

  template: `
    <main class="workspace">

      <header>

        <strong>ClaimFlow</strong>

        <button (click)="auth.logout()">
          Sign out
        </button>

      </header>

      @if (auth.currentUser(); as user) {

        <section class="welcome-card">

          <span class="role">

            {{ user.role }}

          </span>

          <h1>
            Welcome, {{ user.name }}
          </h1>

          <p>
            You have successfully signed in.
          </p>

          <dl>

            <dt>Email address</dt>
            <dd>{{ user.email }}</dd>

            <dt>Role</dt>
            <dd>{{ user.role }}</dd>

            <dt>Market</dt>
            <dd>{{ user.market }}</dd>

          </dl>

          <p class="note">
            Your workspace will be implemented
            in the following frontend stages.
          </p>

        </section>

      }

    </main>
  `,

  styles: [`
    .workspace {
      min-height: 100vh;
      background: #f1f5f9;
      font-family: Arial, sans-serif;
      color: #142c45;
    }

    header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 20px 32px;
      background: #142c45;
      color: white;
    }

    button {
      padding: 10px 18px;
      border: 1px solid #94a3b8;
      border-radius: 6px;
      background: transparent;
      color: white;
      cursor: pointer;
    }

    .welcome-card {
      max-width: 650px;
      margin: 48px auto;
      padding: 32px;
      background: white;
      border: 1px solid #e2e8f0;
      border-radius: 12px;
    }

    .role {
      color: #1e4e79;
      background: #dbeafe;
      padding: 6px 12px;
      border-radius: 6px;
      font-size: 12px;
      font-weight: bold;
    }

    dt {
      color: #64748b;
      font-size: 13px;
      margin-top: 18px;
    }

    dd {
      margin: 6px 0;
      font-weight: 600;
    }

    .note {
      margin-top: 32px;
      color: #64748b;
    }
  `]
})
export class WorkspaceComponent {

  readonly auth = inject(AuthService);
}
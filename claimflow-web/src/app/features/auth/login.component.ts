import {
  Component,
  inject,
  signal
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { Router } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { finalize } from 'rxjs';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {

  private readonly fb = inject(FormBuilder);

  private readonly auth = inject(AuthService);

  private readonly router = inject(Router);

  readonly loading = signal(false);

  readonly error = signal('');

  readonly showPassword = signal(false);

  readonly form = this.fb.nonNullable.group({

    email: [
      '',
      [
        Validators.required,
        Validators.email
      ]
    ],

    password: [
      '',
      Validators.required
    ]
  });


  togglePassword(): void {

    this.showPassword.update(value => !value);
  }


  submit(): void {

    if (this.loading()) {

      return;
    }

    if (this.form.invalid) {

      this.form.markAllAsTouched();

      return;
    }

    this.loading.set(true);

    this.error.set('');

    const { email, password } =
      this.form.getRawValue();

    this.auth.login(email, password).pipe(

      finalize(() => this.loading.set(false))

    ).subscribe({

      next: user => {

        this.form.controls.password.reset('');

        void this.router.navigate([
          this.auth.homePath(user.role)
        ]);
      },

      error: (error: HttpErrorResponse) => {

        if (error.status === 401) {

          this.error.set(
            'Invalid email address or password.'
          );

        } else if (error.status === 0) {

          this.error.set(
            'Unable to connect to the server.'
          );

        } else {

          this.error.set(
            'Unable to sign in. Please try again.'
          );
        }
      }
    });
  }
}
import {
  Component,
  input,
  output
} from '@angular/core';

@Component({

  selector: 'app-error-message',

  standalone: true,

  template: `
    <div class="error-container" role="alert">

      <strong>
        Something went wrong
      </strong>

      <p>{{ message() }}</p>

      @if (retryable()) {

        <button
          type="button"
          (click)="retry.emit()">

          Try again

        </button>

      }

    </div>
  `,

  styles: [`

    .error-container {
      padding: 18px;
      border: 1px solid #fecaca;
      border-radius: 8px;
      background: #fef2f2;
      color: #991b1b;
      font-size: 14px;
    }

    p {
      margin: 8px 0;
      line-height: 1.6;
    }

    button {
      margin-top: 8px;
      padding: 8px 14px;
      background: white;
      border: 1px solid #fca5a5;
      border-radius: 5px;
      color: #991b1b;
      font-weight: 600;
      cursor: pointer;
    }
  `]
})
export class ErrorMessageComponent {

  readonly message = input.required<string>();

  readonly retryable = input(false);

  readonly retry = output<void>();
}
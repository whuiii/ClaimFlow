import {
  Component,
  input
} from '@angular/core';

@Component({

  selector: 'app-loading',

  standalone: true,

  template: `
    <div class="loading-container" role="status">

      <div
        class="spinner"
        aria-hidden="true">
      </div>

      <p>{{ message() }}</p>

    </div>
  `,

  styles: [`

    .loading-container {
      min-height: 180px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 12px;
      color: #64748b;
      font-size: 14px;
    }

    .spinner {
      width: 30px;
      height: 30px;
      border: 3px solid #dbeafe;
      border-top-color: #3978b5;
      border-radius: 50%;
      animation: spin 0.8s linear infinite;
    }

    @keyframes spin {
      to {
        transform: rotate(360deg);
      }
    }

    @media (prefers-reduced-motion: reduce) {
      .spinner {
        animation: none;
      }
    }
  `]
})
export class LoadingComponent {

  readonly message = input('Loading...');
}
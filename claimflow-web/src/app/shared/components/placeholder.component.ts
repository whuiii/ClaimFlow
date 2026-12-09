import {
  Component,
  inject
} from '@angular/core';

import {
  ActivatedRoute
} from '@angular/router';

@Component({

  selector: 'app-placeholder',

  standalone: true,

  template: `
    <section class="placeholder-page">

      <h1>{{ title }}</h1>

      <p class="description">
        {{ description }}
      </p>

      <div class="placeholder-card">

        <span class="placeholder-icon">▤</span>

        <h2>Page under development</h2>

        <p>
          This feature will be implemented
          in the following development stage.
        </p>

      </div>

    </section>
  `,

  styles: [`

    h1 {
      margin: 0 0 8px;
      font-size: 28px;
      color: #142c45;
    }

    .description {
      color: #64748b;
      font-size: 14px;
      margin-bottom: 28px;
    }

    .placeholder-card {
      padding: 60px 24px;
      text-align: center;
      background: white;
      border: 1px dashed #cbd5e1;
      border-radius: 10px;
      color: #64748b;
    }

    .placeholder-icon {
      display: inline-grid;
      place-items: center;
      width: 56px;
      height: 56px;
      border-radius: 12px;
      color: #3978b5;
      background: #eaf1f8;
      font-size: 26px;
    }

    h2 {
      font-size: 19px;
      color: #142c45;
    }

    p {
      line-height: 1.6;
    }
  `]
})
export class PlaceholderComponent {

  private readonly route = inject(ActivatedRoute);

  get title(): string {

    return this.route.snapshot.data['title']
      ?? 'Workspace';
  }

  get description(): string {

    return this.route.snapshot.data['description']
      ?? '';
  }
}
import {
  Component,
  input,
  output
} from '@angular/core';

@Component({
  selector: 'app-market-filter',

  standalone: true,

  template: `

    <div class="market-filter">

      <label for="reportMarket">
        Reporting market
      </label>

      <select
        id="reportMarket"
        [value]="market()"
        [disabled]="disabled()"
        (change)="changeMarket($event)">

        <option value="">
          All markets
        </option>

        <option value="MY">
          Malaysia
        </option>

        <option value="SG">
          Singapore
        </option>

      </select>

    </div>
  `,

  styles: [`

    .market-filter {
      display: flex;
      flex-direction: column;
      gap: 7px;
    }

    label {
      color: #64748b;
      font-size: 12px;
      font-weight: 600;
    }

    select {
      min-width: 180px;
      padding: 11px 14px;
      background: white;
      color: #334155;
      border: 1px solid #cbd5e1;
      border-radius: 7px;
      font-size: 14px;
    }

    select:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

  `]
})
export class MarketFilterComponent {

  readonly market = input('');

  readonly disabled = input(false);

  readonly marketChange = output<string>();


  changeMarket(event: Event): void {

    const select =
      event.target as HTMLSelectElement;

    this.marketChange.emit(select.value);
  }
}
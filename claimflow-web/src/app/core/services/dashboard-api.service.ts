import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  DashboardSummary,
  OfficerWorkload,
  Liability
} from '../models/dashboard.models';

@Injectable({
  providedIn: 'root'
})
export class DashboardApiService {

  private readonly http = inject(HttpClient);

  private readonly baseUrl = '/api/dashboard';


  getSummary(
    market?: string
  ): Observable<DashboardSummary> {

    return this.http.get<DashboardSummary>(
      `${this.baseUrl}/summary`,
      {
        params: this.marketParams(market)
      }
    );
  }


  getWorkload(
    market?: string
  ): Observable<OfficerWorkload[]> {

    return this.http.get<OfficerWorkload[]>(
      `${this.baseUrl}/workload`,
      {
        params: this.marketParams(market)
      }
    );
  }


  getLiability(
    market?: string
  ): Observable<Liability[]> {

    return this.http.get<Liability[]>(
      `${this.baseUrl}/liability`,
      {
        params: this.marketParams(market)
      }
    );
  }


  private marketParams(
    market?: string
  ): HttpParams {

    let params = new HttpParams();

    if (market && market !== 'ALL') {

      params = params.set('market', market);
    }

    return params;
  }
}
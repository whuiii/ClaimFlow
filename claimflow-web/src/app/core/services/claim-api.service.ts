import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpHeaders,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Claim,
  Policy,
  ClaimStatus,
  CreateClaimRequest,
  PageResponse,
  ClaimHistory,
  ClaimMessage,
  AssessmentRequest,
  ApproveClaimRequest,
  RejectClaimRequest,
  ClaimMessageRequest
} from '../models/claim.models';

@Injectable({
  providedIn: 'root'
})
export class ClaimApiService {

  private readonly http = inject(HttpClient);

  private readonly baseUrl = '/api';


  // ============================================
  // CLAIMANT OPERATIONS
  // ============================================

  getMyPolicies(): Observable<Policy[]> {

    return this.http.get<Policy[]>(
      `${this.baseUrl}/policies/my`
    );
  }


  getMyClaims(
    page = 0,
    size = 20
  ): Observable<PageResponse<Claim>> {

    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponse<Claim>>(
      `${this.baseUrl}/claims/my`,
      { params }
    );
  }


  createClaim(
    request: CreateClaimRequest,
    idempotencyKey: string
  ): Observable<Claim> {

    const headers = new HttpHeaders()
      .set('Idempotency-Key', idempotencyKey);

    return this.http.post<Claim>(
      `${this.baseUrl}/claims`,
      request,
      { headers }
    );
  }


  // ============================================
  // SHARED CLAIM OPERATIONS
  // ============================================

  getClaim(claimId: string): Observable<Claim> {

    return this.http.get<Claim>(
      `${this.baseUrl}/claims/${claimId}`
    );
  }


  getClaimHistory(
    claimId: string
  ): Observable<ClaimHistory[]> {

    return this.http.get<ClaimHistory[]>(
      `${this.baseUrl}/claims/${claimId}/history`
    );
  }


  getMessages(
    claimId: string
  ): Observable<ClaimMessage[]> {

    return this.http.get<ClaimMessage[]>(
      `${this.baseUrl}/claims/${claimId}/messages`
    );
  }


  // ============================================
  // STAFF CLAIM QUEUE
  // ============================================

  getStaffClaims(options: {

    status?: ClaimStatus;
    market?: string;
    unassignedOnly?: boolean;
    assignedToMe?: boolean;
    page?: number;
    size?: number;

  } = {}): Observable<PageResponse<Claim>> {

    let params = new HttpParams()

      .set('page', options.page ?? 0)

      .set('size', options.size ?? 20)

      .set(
        'unassignedOnly',
        options.unassignedOnly ?? false
      )

      .set(
        'assignedToMe',
        options.assignedToMe ?? false
      );

    if (options.status) {

      params = params.set(
        'status',
        options.status
      );
    }

    if (options.market) {

      params = params.set(
        'market',
        options.market
      );
    }

    return this.http.get<PageResponse<Claim>>(
      `${this.baseUrl}/staff/claims`,
      { params }
    );
  }


  // ============================================
  // OFFICER LIFECYCLE OPERATIONS
  // ============================================

  assignClaim(claimId: string): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/assign`,
      null
    );
  }


  updateAssessment(
    claimId: string,
    request: AssessmentRequest
  ): Observable<Claim> {

    return this.http.patch<Claim>(
      `${this.baseUrl}/claims/${claimId}/assessment`,
      request
    );
  }


  requestInformation(
    claimId: string,
    request: ClaimMessageRequest
  ): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/request-info`,
      request
    );
  }


  respondInformation(
    claimId: string,
    request: ClaimMessageRequest
  ): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/respond-info`,
      request
    );
  }


  approveClaim(
    claimId: string,
    request: ApproveClaimRequest
  ): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/approve`,
      request
    );
  }


  rejectClaim(
    claimId: string,
    request: RejectClaimRequest
  ): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/reject`,
      request
    );
  }


  settleClaim(claimId: string): Observable<Claim> {

    return this.http.post<Claim>(
      `${this.baseUrl}/claims/${claimId}/settle`,
      null
    );
  }
}
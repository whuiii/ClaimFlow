import { Injectable, inject } from '@angular/core';

import {
  HttpClient,
  HttpParams
} from '@angular/common/http';

import { Observable } from 'rxjs';

import { PageResponse } from '../models/claim.models';

import {
  ClaimNotification
} from '../models/notification.models';

@Injectable({
  providedIn: 'root'
})
export class NotificationApiService {

  private readonly http = inject(HttpClient);

  private readonly baseUrl = '/api/notifications';


  getMyNotifications(
    page = 0,
    size = 20
  ): Observable<PageResponse<ClaimNotification>> {

    const params = new HttpParams()

      .set('page', page)

      .set('size', size);

    return this.http.get<
      PageResponse<ClaimNotification>
    >(
      `${this.baseUrl}/my`,
      { params }
    );
  }


  getUnreadCount(): Observable<{
    unreadCount: number
  }> {

    return this.http.get<{
      unreadCount: number
    }>(
      `${this.baseUrl}/unread-count`
    );
  }


  markAsRead(
    notificationId: string
  ): Observable<ClaimNotification> {

    return this.http.patch<ClaimNotification>(
      `${this.baseUrl}/${notificationId}/read`,
      null
    );
  }
}
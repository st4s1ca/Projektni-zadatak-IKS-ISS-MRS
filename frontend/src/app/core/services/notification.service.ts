import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { Notification } from '../../shared/models/notification.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly apiUrl = 'http://localhost:8080/api/notifications';

  private readonly refreshState = signal(0);

  readonly refreshVersion = this.refreshState.asReadonly();

  constructor(private readonly http: HttpClient) {}

  getReceived(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiUrl}/received`);
  }

  getSent(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiUrl}/sent`);
  }

  getUnreadCount(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/unread-count`);
  }

  setReadStatus(id: number, read: boolean): Observable<Notification> {
  return this.http.patch<Notification>(`${this.apiUrl}/${id}/read`, {}, { params: { read } }).pipe(
    tap(() => this.refreshUnreadStatus())
  );
}

  refreshUnreadStatus(): void {
    this.refreshState.update(value => value + 1);
  }
}
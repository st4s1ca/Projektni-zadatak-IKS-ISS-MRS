import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ContentReportReceipt,
  ReportNotification,
  NewContentReport
} from '../../shared/models/report-submission.model';

@Injectable({ providedIn: 'root' })
export class ReportSubmissionService {
  private readonly apiUrl = 'http://localhost:8080/api/reports';

  constructor(private readonly http: HttpClient) {}

  notifications(): Observable<ReportNotification[]> {
    return this.http.get<ReportNotification[]>(`${this.apiUrl}/me/notifications`);
  }

  myReports(): Observable<ContentReportReceipt[]> {
    return this.http.get<ContentReportReceipt[]>(`${this.apiUrl}/me`);
  }

  withdraw(id: number): Observable<ContentReportReceipt> {
    return this.http.patch<ContentReportReceipt>(`${this.apiUrl}/${id}/withdraw`, {});
  }

  submit(request: NewContentReport): Observable<ContentReportReceipt> {
    return this.http.post<ContentReportReceipt>(this.apiUrl, request);
  }
}

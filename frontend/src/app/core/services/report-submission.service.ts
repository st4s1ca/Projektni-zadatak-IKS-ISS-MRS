import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ContentReportReceipt,
  NewContentReport
} from '../../shared/models/report-submission.model';

@Injectable({ providedIn: 'root' })
export class ReportSubmissionService {
  private readonly apiUrl = 'http://localhost:8080/api/reports';

  constructor(private readonly http: HttpClient) {}

  submit(request: NewContentReport): Observable<ContentReportReceipt> {
    return this.http.post<ContentReportReceipt>(this.apiUrl, request);
  }
}

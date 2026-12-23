import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ContentReport } from '../../shared/models/content-report.model';

@Injectable({ providedIn: 'root' })
export class ContentReportService {
  private readonly apiUrl = 'http://localhost:8080/api/admin/reports';
  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<ContentReport[]> {
    return this.http.get<ContentReport[]>(this.apiUrl);
  }
  accept(id: number): Observable<ContentReport> {
    return this.http.patch<ContentReport>(`${this.apiUrl}/${id}/accept`, {});
  }
  reject(id: number, reason: string): Observable<ContentReport> {
    return this.http.patch<ContentReport>(`${this.apiUrl}/${id}/reject`, { razlog: reason });
  }
  removeContent(id: number): Observable<ContentReport> {
    return this.http.post<ContentReport>(`${this.apiUrl}/${id}/remove-content`, {});
  }
}

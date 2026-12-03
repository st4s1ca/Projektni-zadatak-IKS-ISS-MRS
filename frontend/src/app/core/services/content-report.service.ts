import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

import {
  ContentReport,
  ReportStatus,
} from '../../shared/models/content-report.model';

@Injectable({
  providedIn: 'root',
})
export class ContentReportService {
  private readonly reports = new BehaviorSubject<ContentReport[]>([
    {
      id: 'report-1',
      reason: 'Neprimeren sadržaj u opisu recepta.',
      reportedBy: 'Korisnik 1',
      reportedAt: '2026-11-25',
      status: ReportStatus.NOVA,
      content: {
        id: 'recipe-1',
        type: 'Recept',
        title: 'Recept 1',
        preview: 'Primer teksta opisa prvog recepta.',
      },
    },
    {
      id: 'report-2',
      reason: 'Uvredljiv komentar.',
      reportedBy: 'Korisnik 2',
      reportedAt: '2026-11-24',
      status: ReportStatus.NOVA,
      content: {
        id: 'comment-1',
        type: 'Komentar',
        title: 'Komentar 1',
        preview: 'Primer teksta prijavljenog komentara.',
      },
    },
    {
      id: 'report-3',
      reason: 'Sumnja na netačne informacije o sastojcima.',
      reportedBy: 'Korisnik 3',
      reportedAt: '2026-11-23',
      status: ReportStatus.NOVA,
      content: {
        id: 'recipe-2',
        type: 'Recept',
        title: 'Recept 2',
        preview: 'Primer spiska sastojaka: ovsene pahuljice, mleko i med.',
      },
    },
  ]);

  getAll(): Observable<ContentReport[]> {
    return this.reports.asObservable();
  }

  accept(id: string): void {
    this.resolve(id, ReportStatus.PRIHVACENA);
  }

  reject(id: string, rawReason: string): string | null {
    const reason = rawReason.trim();

    if (!reason) {
      return 'Unesi razlog odbijanja prijave.';
    }

    if (!this.resolve(id, ReportStatus.ODBIJENA, reason)) {
      return 'Ova prijava je već obrađena.';
    }

    return null;
  }

  removeContent(reportId: string): void {
    const reports = this.reports.value;
    const accepted = reports.find(report =>
      report.id === reportId && report.status === ReportStatus.PRIHVACENA
    );

    if (!accepted || accepted.content.removed) {
      return;
    }

    this.reports.next(reports.map(report =>
      report.content.id === accepted.content.id &&
      report.content.type === accepted.content.type
        ? { ...report, content: { ...report.content, removed: true } }
        : report
    ));
  }

  private resolve(
    id: string,
    status: ReportStatus,
    rejectionReason?: string
  ): boolean {
    const reports = this.reports.value;
    const current = reports.find(report =>
      report.id === id && report.status === ReportStatus.NOVA
    );

    if (!current) {
      return false;
    }

    this.reports.next(reports.map(report =>
      report === current ? { ...report, status, rejectionReason } : report
    ));

    return true;
  }
}
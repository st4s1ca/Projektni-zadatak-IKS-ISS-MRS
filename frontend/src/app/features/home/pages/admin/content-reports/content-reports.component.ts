import { Component } from '@angular/core';

import { ContentReportService } from '../../../../../core/services/content-report.service';
import {
  ContentReport,
  ReportStatus,
} from '../../../../../shared/models/content-report.model';

@Component({
  selector: 'app-content-reports',
  standalone: false,
  styleUrl: './content-reports.component.scss',
  templateUrl: './content-reports.component.html',
})
export class ContentReports {
  readonly reports$;
  readonly newStatus = ReportStatus.NOVA;
  readonly acceptedStatus = ReportStatus.PRIHVACENA;

  readonly statusLabels: Record<ReportStatus, string> = {
    [ReportStatus.NOVA]: 'Novo',
    [ReportStatus.PRIHVACENA]: 'Prihvaćena',
    [ReportStatus.ODBIJENA]: 'Odbijena',
    [ReportStatus.POVUCENA]: 'Povučena',
  };

  rejectingId: string | null = null;
  rejectionReason = '';
  errorMessage = '';

  constructor(private readonly reportService: ContentReportService) {
    this.reports$ = reportService.getAll();
  }

  accept(id: string): void {
    this.reportService.accept(id);

    if (this.rejectingId === id) {
      this.cancelRejection();
    }
  }

  openRejection(id: string): void {
    this.cancelRejection();
    this.rejectingId = id;
  }

  reject(id: string): void {
    const error = this.reportService.reject(id, this.rejectionReason);

    if (error) {
      this.errorMessage = error;
      return;
    }

    this.cancelRejection();
  }

  cancelRejection(): void {
    this.rejectingId = null;
    this.rejectionReason = '';
    this.errorMessage = '';
  }

  removeContent(report: ContentReport): void {
    if (window.confirm(`Da li želite da uklonite „${report.content.title}“?`)) {
      this.reportService.removeContent(report.id);
    }
  }
}
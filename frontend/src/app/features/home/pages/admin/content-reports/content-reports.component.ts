import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ContentReportService } from '../../../../../core/services/content-report.service';
import { ContentReport, ReportStatus } from '../../../../../shared/models/content-report.model';
import { AdminColumn } from '../admin-table/admin-table.component';

@Component({
  selector: 'app-content-reports',
  standalone: false,
  styleUrl: './content-reports.component.scss',
  templateUrl: './content-reports.component.html',
})
export class ContentReports implements OnInit {

  readonly columns: AdminColumn<ContentReport>[] = [
  { label: 'Report', value: row => row.naslov },
  { label: 'Reported by', value: row => row.podnosilac },
  { label: 'Date', value: row => Date.parse(row.datumPodnosenja), descending: true },
  { label: 'Status', value: row => this.statusLabels[row.status] },
  ];

  reports: ContentReport[] = [];
  loading = true;
  savingId: number | null = null;
  rejectingId: number | null = null;
  rejectionReason = '';
  errorMessage = '';
  successMessage = '';

  readonly statusLabels: Record<ReportStatus, string> = {
    NOVA: 'New', PRIHVACENA: 'Accepted',
    ODBIJENA: 'Rejected', POVUCENA: 'Withdrawn'
  };

  readonly reportTypes: Record<string, string> = {
    RECEPT: 'Recipe', KOMENTAR: 'Comment', FOTOGRAFIJA: 'Photo'
  };

  displayTitle(title: string): string {
    return title.replace(/^Recept (#\d+)$/, 'Recipe $1')
      .replace(/^Komentar (#\d+)$/, 'Comment $1')
      .replace(/^Fotografija (#\d+)$/, 'Photo $1');
  }

  constructor(private readonly api: ContentReportService,
              private readonly cdr: ChangeDetectorRef) {}

  ngOnInit(): void { this.reload(); }

  reload(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.getAll().subscribe({
      next: reports => { this.reports = reports; this.loading = false; this.cdr.markForCheck(); },
      error: error => {
        this.loading = false;
        this.errorMessage = error.status === 403
          ? 'You do not have permission to view content reports.'
          : 'Unable to load content reports.';
        this.cdr.markForCheck();
      }
    });
  }

  accept(id: number): void {
    if (this.savingId !== null) return;
    this.savingId = id;
    this.errorMessage = '';
    this.api.accept(id).subscribe({
      next: updated => { this.updated(updated, 'Report accepted.'); this.loadLatest(); },
      error: error => this.failed(error)
    });
  }

  openRejection(id: number): void {
    this.cancelRejection();
    this.rejectingId = id;
  }

  reject(id: number): void {
    if (this.savingId !== null) return;
    const reason = this.rejectionReason.trim();
    if (reason.length < 5 || reason.length > 1000) {
      this.errorMessage = 'Enter a rejection reason (5–1,000 characters).';
      return;
    }
    this.savingId = id;
    this.errorMessage = '';
    this.api.reject(id, reason).subscribe({
      next: updated => { this.updated(updated, 'Report rejected.'); this.cancelRejection(); this.loadLatest(); },
      error: error => this.failed(error)
    });
  }

  cancelRejection(): void {
    this.rejectingId = null;
    this.rejectionReason = '';
  }

  removeContent(report: ContentReport): void {
    if (this.savingId !== null || report.status !== 'PRIHVACENA' || report.sadrzajUklonjen) return;
    if (!window.confirm(`Remove the reported content "${report.naslov}"?`)) return;
    this.savingId = report.id;
    this.errorMessage = '';
    this.api.removeContent(report.id).subscribe({
      next: updated => { this.updated(updated, 'Reported content removed.'); this.loadLatest(); },
      error: error => this.failed(error)
    });
  }

  private updated(item: ContentReport, message: string): void {
    this.reports = this.reports.map(report => report.id === item.id ? item : report);
    this.savingId = null;
    this.errorMessage = '';
    this.successMessage = message;
    this.cdr.markForCheck();
  }

  private failed(error: { status?: number }): void {
    this.savingId = null;
    this.errorMessage = error.status === 409
      ? 'This report has already been reviewed or the content was removed. Refresh the list.'
      : 'The action could not be completed. Please try again.';
    this.loadLatest();
    this.cdr.markForCheck();
  }

  private loadLatest(): void {
    this.api.getAll().subscribe({
      next: reports => { this.reports = reports; this.cdr.markForCheck(); },
      error: () => this.cdr.markForCheck()
    });
  }
}

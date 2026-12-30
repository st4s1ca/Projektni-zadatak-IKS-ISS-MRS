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
  { label: 'Prijava', value: row => row.naslov },
  { label: 'Prijavio', value: row => row.podnosilac },
  { label: 'Datum', value: row => Date.parse(row.datumPodnosenja), descending: true },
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
    NOVA: 'Nova', PRIHVACENA: 'Prihvaćena',
    ODBIJENA: 'Odbijena', POVUCENA: 'Povučena'
  };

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
          ? 'Nemaš pravo pristupa administratorskim prijavama.'
          : 'Učitavanje prijava nije uspelo.';
        this.cdr.markForCheck();
      }
    });
  }

  accept(id: number): void {
    if (this.savingId !== null) return;
    this.savingId = id;
    this.errorMessage = '';
    this.api.accept(id).subscribe({
      next: updated => { this.updated(updated, 'Prijava je prihvaćena.'); this.loadLatest(); },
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
      this.errorMessage = 'Unesi razlog odbijanja (5–1000 karaktera).';
      return;
    }
    this.savingId = id;
    this.errorMessage = '';
    this.api.reject(id, reason).subscribe({
      next: updated => { this.updated(updated, 'Prijava je odbijena.'); this.cancelRejection(); this.loadLatest(); },
      error: error => this.failed(error)
    });
  }

  cancelRejection(): void {
    this.rejectingId = null;
    this.rejectionReason = '';
  }

  removeContent(report: ContentReport): void {
    if (this.savingId !== null || report.status !== 'PRIHVACENA' || report.sadrzajUklonjen) return;
    if (!window.confirm(`Ukloniti prijavljeni sadržaj „${report.naslov}“?`)) return;
    this.savingId = report.id;
    this.errorMessage = '';
    this.api.removeContent(report.id).subscribe({
      next: updated => { this.updated(updated, 'Prijavljeni sadržaj je uklonjen.'); this.loadLatest(); },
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
      ? 'Prijava je već obrađena ili je sadržaj uklonjen. Osveži spisak.'
      : 'Akcija nije uspela. Pokušaj ponovo.';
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

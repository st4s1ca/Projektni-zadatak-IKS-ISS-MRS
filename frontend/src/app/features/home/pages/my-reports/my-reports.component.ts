import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ReportSubmissionService } from '../../../../core/services/report-submission.service';
import { ContentReportReceipt, SubmissionStatus } from '../../../../shared/models/report-submission.model';

@Component({
  selector: 'app-my-reports',
  standalone: false,
  templateUrl: './my-reports.component.html',
  styleUrl: './my-reports.component.scss'
})
export class MyReports implements OnInit {
  reports: ContentReportReceipt[] = [];
  loading = true;
  withdrawingId: number | null = null;
  errorMessage = '';
  successMessage = '';

  readonly labels: Record<SubmissionStatus, string> = {
    NOVA: 'New', PRIHVACENA: 'Approved', ODBIJENA: 'Rejected', POVUCENA: 'Withdrawn'
  };
  readonly types: Record<string, string> = {
    RECEPT: 'Recipe', KOMENTAR: 'Comment', FOTOGRAFIJA: 'Photo'
  };

  constructor(private readonly api: ReportSubmissionService,
              private readonly cdr: ChangeDetectorRef) {}

  ngOnInit(): void { this.reload(); }

  reload(): void {
    this.loading = true;
    this.errorMessage = '';
    this.api.myReports().subscribe({
      next: reports => {
        this.reports = reports;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: error => {
        this.loading = false;
        this.errorMessage = error.status === 401
          ? 'Loging to see your reports.'
          : 'Reports are nor available at the moment.';
        this.cdr.markForCheck();
      }
    });
  }

  withdraw(report: ContentReportReceipt): void {
    if (report.status !== 'NOVA' || this.withdrawingId !== null) return;
    this.withdrawingId = report.id;
    this.errorMessage = '';
    this.successMessage = '';
    this.api.withdraw(report.id).subscribe({
      next: updated => {
        this.reports = this.reports.map(item => item.id === updated.id ? updated : item);
        this.withdrawingId = null;
        this.successMessage = `Report #${updated.id} is withdrawn and remains in history.`;
        this.cdr.markForCheck();
      },
      error: error => {
        this.withdrawingId = null;
        this.errorMessage = error.status === 409
          ? 'Report has been approved, refresh your page'
          : 'Withdrawal failed.';
        this.reloadKeepingMessage();
      }
    });
  }

  private reloadKeepingMessage(): void {
    const error = this.errorMessage;
    this.api.myReports().subscribe({
      next: reports => { this.reports = reports; this.errorMessage = error; this.cdr.markForCheck(); },
      error: () => this.cdr.markForCheck()
    });
  }
}

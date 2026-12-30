import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ReportSubmissionService } from '../../../../core/services/report-submission.service';
import { ContentReportReceipt, ReportNotification, SubmissionStatus } from '../../../../shared/models/report-submission.model';
import { translateReportDecision } from '../../../../shared/models/utils/system-notifications';

@Component({
  selector: 'app-my-reports',
  standalone: false,
  templateUrl: './my-reports.component.html',
  styleUrl: './my-reports.component.scss'
})
export class MyReports implements OnInit {
  reports: ContentReportReceipt[] = [];
  notifications: ReportNotification[] = [];
  notificationError = '';
  loading = true;
  withdrawingId: number | null = null;
  errorMessage = '';
  successMessage = '';

  readonly labels: Record<SubmissionStatus, string> = {
    NOVA: 'New', PRIHVACENA: 'Accepted', ODBIJENA: 'Rejected', POVUCENA: 'Withdrawn'
  };
  readonly types: Record<string, string> = {
    RECEPT: 'Recipe', KOMENTAR: 'Comment', FOTOGRAFIJA: 'Photo'
  };

  readonly translateDecisionNotification = translateReportDecision;

  constructor(private readonly api: ReportSubmissionService,
              private readonly cdr: ChangeDetectorRef) {}

  ngOnInit(): void { this.reload(); this.loadNotifications(); }

  loadNotifications(): void {
    this.api.notifications().subscribe({
      next: notifications => {
        this.notifications = notifications;
        this.notificationError = '';
        this.cdr.markForCheck();
      },
      error: () => {
        this.notificationError = 'Notifications are currently unavailable.';
        this.cdr.markForCheck();
      }
    });
  }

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
          ? 'Please sign in again to view your reports.'
          : 'Reports are currently unavailable.';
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
        this.successMessage = `Report #${updated.id} has been withdrawn and will remain in your history.`;
        this.cdr.markForCheck();
      },
      error: error => {
        this.withdrawingId = null;
        this.errorMessage = error.status === 409
          ? 'This report has already been reviewed. Refresh the list.'
          : 'Unable to withdraw the report.';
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

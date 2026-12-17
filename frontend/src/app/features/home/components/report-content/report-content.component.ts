import { ChangeDetectorRef, Component, Input } from '@angular/core';
import { AuthService } from '../../../../core/services/auth.service';
import { ReportSubmissionService } from '../../../../core/services/report-submission.service';
import { ReportTargetType } from '../../../../shared/models/report-submission.model';

@Component({
  selector: 'app-report-content',
  standalone: false,
  templateUrl: './report-content.component.html',
  styleUrl: './report-content.component.scss'
})
export class ReportContentComponent {
  @Input({ required: true }) contentType!: ReportTargetType;
  @Input({ required: true }) contentId!: number;
  @Input() label = 'Report';

  opened = false;
  reason = '';
  sending = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    public readonly auth: AuthService,
    private readonly reports: ReportSubmissionService,
    private readonly cdr: ChangeDetectorRef
  ) {}

  toggle(): void {
    if (this.sending) return;
    this.opened = !this.opened;
    this.reason = '';
    this.errorMessage = '';
    this.successMessage = '';
  }

  submit(): void {
    if (this.sending || !this.auth.isAuthenticated()) return;
    const trimmed = this.reason.trim();
    if (trimmed.length < 5 || trimmed.length > 1000) {
      this.errorMessage = 'Please provide a reason (5–1000 characters).';
      return;
    }
    this.sending = true;
    this.errorMessage = '';
    this.reports.submit({
      tipSadrzaja: this.contentType,
      sadrzajId: this.contentId,
      razlog: trimmed
    }).subscribe({
      next: receipt => {
        this.sending = false;
        this.opened = false;
        this.reason = '';
        this.successMessage = `Report #${receipt.id} submitted (status: NEW).`;
        this.cdr.markForCheck();
      },
      error: error => {
        this.sending = false;
        this.errorMessage = error.status === 401 || error.status === 403
          ? 'Please log in again to submit a report.'
          : error.status === 404
            ? 'This content no longer exists.'
            : 'Could not submit the report. Please try again.';
        this.cdr.markForCheck();
      }
    });
  }
}

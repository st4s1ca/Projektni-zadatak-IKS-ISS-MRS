import { ReportTargetType, SubmissionStatus } from './report-submission.model';

export type ReportStatus = SubmissionStatus;

// Odgovara DTO-u sa GET /api/admin/reports. Nema vise lokalnih mock podataka.
export interface ContentReport {
  id: number;
  tipSadrzaja: ReportTargetType;
  sadrzajId: number;
  razlog: string;
  podnosilac: string;
  datumPodnosenja: string;
  status: ReportStatus;
  razlogOdbijanja: string | null;
  datumObrade: string | null;
  sadrzajUklonjen: boolean;
  naslov: string;
  pregled: string | null;
  fotografijaUrl: string | null;
  receptId: number | null;
}

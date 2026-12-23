export type ReportTargetType = 'RECEPT' | 'KOMENTAR' | 'FOTOGRAFIJA';
export type SubmissionStatus = 'NOVA' | 'PRIHVACENA' | 'ODBIJENA' | 'POVUCENA';

export interface NewContentReport {
  tipSadrzaja: ReportTargetType;
  sadrzajId: number;
  razlog: string;
}

export interface ContentReportReceipt extends NewContentReport {
  id: number;
  podnosilacId: string;
  datumPodnosenja: string;
  status: SubmissionStatus;
  razlogOdbijanja?: string | null;
  datumObrade?: string | null;
}

export interface ReportNotification {
  id: number;
  prijavaId: number;
  status: 'PRIHVACENA' | 'ODBIJENA';
  poruka: string;
  datumKreiranja: string;
}

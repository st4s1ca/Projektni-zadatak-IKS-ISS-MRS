export enum ReportStatus {
  PRIHVACENA = 'PRIHVACENA',
  ODBIJENA = 'ODBIJENA',
  POVUCENA = 'POVUCENA',
  NOVA = 'NOVA',
}

export interface ReportedContent {
  id: string;
  type: 'Recept' | 'Komentar' | 'Fotografija';
  title: string;
  preview: string;
  removed?: boolean;
}

export interface ContentReport {
  id: string;
  reason: string;
  reportedBy: string;
  reportedAt: string;
  status: ReportStatus;
  content: ReportedContent;
  rejectionReason?: string;
}
export enum SuggestionStatus {
  NOV = 'NOV',
  PRIHVACEN = 'PRIHVACEN',
  ODBIJEN = 'ODBIJEN',
  REGULISAN = 'REGULISAN',
}

export interface CategorySuggestion {
  id: string;
  element: string;
  proposedName: string;
  status: SuggestionStatus;
  explanation?: string;
  submittedBy: string;
  submittedAt: string;
  resolvedCategoryName?: string;
}
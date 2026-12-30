import { Component, ChangeDetectorRef } from '@angular/core';import { HttpErrorResponse } from '@angular/common/http';
import { catchError, finalize, Observable, of } from 'rxjs';
import { AdminColumn } from '../admin-table/admin-table.component';
import { CategorySuggestionService } from '../../../../../core/services/category-suggestion.service';
import { IngredientCategoryService } from '../../../../../core/services/ingredient-category.service';

import {
  CategorySuggestion,
  SuggestionStatus
} from '../../../../../shared/models/category-suggestion.model';

import {
  IngredientCategory
} from '../../../../../shared/models/ingredient-category.model';

@Component({
  selector: 'app-category-suggestions',
  standalone: false,
  styleUrl: './category-suggestions.component.scss',
  templateUrl: './category-suggestions.component.html',
})
export class CategorySuggestions {

  readonly columns: AdminColumn<CategorySuggestion>[] = [
  { label: 'Predlog', value: row => row.proposedName },
  { label: 'Predložio', value: row => row.submittedBy },
  { label: 'Datum', value: row => Date.parse(row.submittedAt), descending: true },
  { label: 'Status', value: row => this.statusLabels[row.status] },
  ];

  suggestions$: Observable<CategorySuggestion[]>;
  categories$: Observable<IngredientCategory[]>;

  readonly newStatus = SuggestionStatus.NOV;

  readonly statusLabels: Record<SuggestionStatus, string> = {
    [SuggestionStatus.NOV]: 'Na čekanju',
    [SuggestionStatus.PRIHVACEN]: 'Prihvaćen',
    [SuggestionStatus.ODBIJEN]: 'Odbijen',
    [SuggestionStatus.REGULISAN]: 'Predložena druga kategorija',
  };

  alternativeForId: string | null = null;
  alternativeCategoryId: number | null = null;

  errorMessage = '';
  loadError = '';
  categoriesError = '';
  processing = false;

  constructor(
    private readonly suggestionService: CategorySuggestionService,
    private readonly categoryService: IngredientCategoryService,
    private readonly cdr: ChangeDetectorRef
  ) {
    this.suggestions$ = this.loadSuggestions();
    this.categories$ = this.loadCategories();
  }

  private loadSuggestions(): Observable<CategorySuggestion[]> {
    this.loadError = '';

    return this.suggestionService.getAll().pipe(
      catchError(error => {
        this.loadError = this.getErrorMessage(
          error,
          'Nije moguće učitati predloge kategorija.'
        );

        return of([]);
      })
    );
  }

  private loadCategories(): Observable<IngredientCategory[]> {
    this.categoriesError = '';

    return this.categoryService.getAll().pipe(
      catchError(error => {
        this.categoriesError = this.getErrorMessage(
          error,
          'Nije moguće učitati kategorije namirnica.'
        );

        return of([]);
      })
    );
  }

  accept(id: string): void {
    this.processSuggestion(id, this.suggestionService.accept(id));
  }

  reject(id: string): void {
    this.processSuggestion(id, this.suggestionService.reject(id));
  }

  openAlternative(id: string): void {
    this.errorMessage = '';
    this.alternativeForId = id;
    this.alternativeCategoryId = null;
    this.categories$ = this.loadCategories();
  }

  saveAlternative(id: string): void {

    if (
      this.alternativeForId !== id ||
      this.alternativeCategoryId === null
    ) {
      return;
    }

    this.processSuggestion(
      id,
      this.suggestionService.proposeAlternative(
        id,
        this.alternativeCategoryId
      )
    );
  }

  cancelAlternative(): void {
    this.alternativeForId = null;
    this.alternativeCategoryId = null;
  }

  private processSuggestion(
    id: string,
    request$: Observable<CategorySuggestion>
  ): void {

    if (this.processing) {
      return;
    }

    this.errorMessage = '';
    this.processing = true;

    request$
      .pipe(
  finalize(() => {
    this.processing = false;
    this.cdr.markForCheck();
  })
)
      .subscribe({
        next: () => {
          if (this.alternativeForId === id) {
            this.cancelAlternative();
          }

          this.suggestions$ = this.loadSuggestions();
          this.categories$ = this.loadCategories();
        },

        error: (error: HttpErrorResponse) => {
          this.errorMessage = this.getErrorMessage(
            error,
            'Došlo je do greške prilikom obrade predloga.'
          );
        }
      });
  }

  private getErrorMessage(
    error: HttpErrorResponse,
    fallback: string
  ): string {

    if (typeof error.error === 'string' && error.error.trim()) {
      return error.error;
    }

    return error.error?.message || fallback;
  }
}
import { Component } from '@angular/core';

import { CategorySuggestionService } from '../../../../../core/services/category-suggestion.service';
import { IngredientCategoryService } from '../../../../../core/services/ingredient-category.service';
import { SuggestionStatus } from '../../../../../shared/models/category-suggestion.model';

@Component({
  selector: 'app-category-suggestions',
  standalone: false,
  styleUrl: './category-suggestions.component.scss',
  templateUrl: './category-suggestions.component.html',
})
export class CategorySuggestions {
  readonly suggestions$;
  readonly categories$;
  readonly newStatus = SuggestionStatus.NOV;

  readonly statusLabels: Record<SuggestionStatus, string> = {
    [SuggestionStatus.NOV]: 'Na čekanju',
    [SuggestionStatus.PRIHVACEN]: 'Prihvaćen',
    [SuggestionStatus.ODBIJEN]: 'Odbijen',
    [SuggestionStatus.REGULISAN]: 'Predložena druga kategorija',
  };

  alternativeForId: string | null = null;
  alternativeCategoryId: number | null = null;

  constructor(
    private readonly suggestionService: CategorySuggestionService,
    categoryService: IngredientCategoryService
  ) {
    this.suggestions$ = suggestionService.getAll();
    this.categories$ = categoryService.getAll();
  }

  accept(id: string): void {
    this.suggestionService.accept(id);

    if (this.alternativeForId === id) {
      this.cancelAlternative();
    }
  }

  reject(id: string): void {
    this.suggestionService.reject(id);

    if (this.alternativeForId === id) {
      this.cancelAlternative();
    }
  }

  openAlternative(id: string): void {
    this.alternativeForId = id;
    this.alternativeCategoryId = null;
  }

  saveAlternative(id: string): void {
    if (this.alternativeForId === id && this.alternativeCategoryId !== null) {
      this.suggestionService.proposeAlternative(id, this.alternativeCategoryId);
      this.cancelAlternative();
    }
  }

  cancelAlternative(): void {
    this.alternativeForId = null;
    this.alternativeCategoryId = null;
  }
}
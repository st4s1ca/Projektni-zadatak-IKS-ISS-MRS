import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, take } from 'rxjs';

import {
  CategorySuggestion,
  SuggestionStatus,
} from '../../shared/models/category-suggestion.model';
import { IngredientCategoryService } from './ingredient-category.service';

@Injectable({
  providedIn: 'root',
})
export class CategorySuggestionService {
  private readonly suggestions = new BehaviorSubject<CategorySuggestion[]>([
    {
      id: 'suggestion-1',
      element: 'Ovseni napitak',
      proposedName: 'Biljni napici',
      explanation: 'Kategorija za ovsene, bademove i sojine napitke.',
      status: SuggestionStatus.NOV,
      submittedBy: 'Korisnik 1',
      submittedAt: '2026-11-24',
    },
    {
      id: 'suggestion-2',
      element: 'Suve šljive',
      proposedName: 'Sušeno voće',
      explanation: 'Predlog izdvajanja sušenog voća u posebnu kategoriju.',
      status: SuggestionStatus.NOV,
      submittedBy: 'Korisnik 2',
      submittedAt: '2026-11-22',
    },
  ]);

  constructor(private readonly categoryService: IngredientCategoryService) {}

  getAll(): Observable<CategorySuggestion[]> {
    return this.suggestions.asObservable();
  }

  accept(id: string): void {
    this.categoryService.getAll().pipe(take(1)).subscribe(categories => {
      const suggestion = this.suggestions.value.find(item =>
        item.id === id && item.status === SuggestionStatus.NOV
      );

      if (!suggestion) {
        return;
      }

      const name = suggestion.proposedName.trim();
      const existing = categories.find(category =>
        category.name.trim().toLowerCase() === name.toLowerCase()
      );

      if (!existing) {
        this.categoryService.add(name);
      }

      this.resolve(id, SuggestionStatus.PRIHVACEN, existing?.name ?? name);
    });
  }

  reject(id: string): void {
    this.resolve(id, SuggestionStatus.ODBIJEN);
  }

  proposeAlternative(id: string, categoryId: number): void {
    this.categoryService.getAll().pipe(take(1)).subscribe(categories => {
      const category = categories.find(item => item.id === categoryId);

      if (category) {
        this.resolve(id, SuggestionStatus.REGULISAN, category.name);
      }
    });
  }

  private resolve(
    id: string,
    status: SuggestionStatus,
    resolvedCategoryName?: string
  ): void {
    this.suggestions.next(this.suggestions.value.map(suggestion =>
      suggestion.id === id && suggestion.status === SuggestionStatus.NOV
        ? { ...suggestion, status, resolvedCategoryName }
        : suggestion
    ));
  }
}
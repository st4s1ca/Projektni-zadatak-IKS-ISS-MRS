import {
  Component, computed, DestroyRef, EventEmitter, inject, Input, OnInit, Output, signal
} from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  catchError, debounceTime, distinctUntilChanged, EMPTY, merge, startWith, Subject, switchMap
} from 'rxjs';

import { IngredientService } from '../../../../core/services/ingredient.service';
import { Allergen } from '../../../../shared/models/allergen.model';
import {
  Ingredient, MeasurementUnit, RecipeIngredientRequest, RecipeIngredientResponse, unitLabels
} from '../../../../shared/models/ingredient.model';
import { CategorySuggestionService } from '../../../../core/services/category-suggestion.service';

interface IngredientRow {
  ingredient: Ingredient;
  quantity: string;
  unit: MeasurementUnit;
}

interface IngredientChange {
  id: number;
  name: string;
  before?: string;
  after?: string;
}

@Component({
  selector: 'app-recipe-ingredients',
  standalone: false,
  templateUrl: './recipe-ingredients.component.html',
  styleUrl: './recipe-ingredients.component.scss'
})
export class RecipeIngredientsComponent implements OnInit {
  @Input() initialIngredients: RecipeIngredientResponse[] = [];
  @Input() disabled = false;

  // null označava neispravan unos, a [] namerno prazan spisak.
  @Output() ingredientsChange = new EventEmitter<RecipeIngredientRequest[] | null>();

  private readonly destroyRef = inject(DestroyRef);
  private readonly queries = new Subject<string>();
  private readonly retries = new Subject<string>();

  readonly units = unitLabels;
  readonly rows = signal<IngredientRow[]>([]);
  readonly results = signal<Ingredient[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly selectedIds = computed(() => new Set(this.rows().map(row => row.ingredient.id)));
  readonly changes = computed(() => {
    const changes: IngredientChange[] = [];
    const previous = new Map(this.initialIngredients.map(item => [item.namirnicaId, item]));

    for (const row of this.rows()) {
      const { id, naziv } = row.ingredient;
      const saved = previous.get(id);
      previous.delete(id);
      const quantity = this.parseQuantity(row.quantity);
      if (saved && saved.kolicina === quantity && saved.jedinica === row.unit) continue;

      changes.push({
        id, name: naziv,
        before: saved && this.formatMeasure(saved.kolicina, saved.jedinica),
        after: this.formatMeasure(quantity, row.unit)
      });
    }

    for (const saved of previous.values()) {
      changes.push({
        id: saved.namirnicaId, name: saved.naziv,
        before: this.formatMeasure(saved.kolicina, saved.jedinica)
      });
    }
    return changes;
  });

  readonly allergens = computed(() => {
    const unique = new Map<number, Allergen>();
    for (const row of this.rows()) {
      for (const allergen of row.ingredient.alergeni) {
        unique.set(allergen.id, allergen);
      }
    }
    return [...unique.values()].sort((a, b) => a.name.localeCompare(b.name));
  });

  private readonly suggestionService = inject(CategorySuggestionService);

  readonly catalog = signal<Ingredient[]>([]);
  readonly catalogLoading = signal(false);
  readonly submitting = signal(false);
  readonly suggestionError = signal('');
  readonly suggestionSuccess = signal('');

  selectedIngredientId: number | null = null;
  proposedName = '';
  explanation = '';

  query = '';
  requestedQuery = '';
  showResults = false;
  ready = false;

  constructor(private readonly ingredientService: IngredientService) {}

  ngOnInit(): void {
    this.ready = this.initialIngredients.length === 0;
    merge(
      this.queries.pipe(debounceTime(300), distinctUntilChanged()),
      this.retries
    ).pipe(
      startWith(''),
      switchMap(query => {
        this.requestedQuery = query;
        this.loading.set(true);
        this.error.set('');
        return this.ingredientService.searchIngredients(query).pipe(
          catchError((error: HttpErrorResponse) => {
            this.loading.set(false);
            this.error.set(error.status === 401 || error.status === 403
              ? 'Please sign in again to load ingredients.'
              : 'Could not load ingredients. Please try again.');
            return EMPTY;
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(ingredients => {
      this.loading.set(false);
      this.results.set(ingredients);
      if (!this.ready) {
        this.loadSavedRows(ingredients);
      }
    });
  }

  private loadSavedRows(catalog: Ingredient[]): void {
    const rows: IngredientRow[] = [];
    for (const saved of this.initialIngredients) {
      const ingredient = catalog.find(item => item.id === saved.namirnicaId);
      if (!ingredient) {
        this.error.set('A saved ingredient is missing from the catalog. Changes cannot be saved.');
        return;
      }
      rows.push({
        ingredient,
        quantity: saved.kolicina?.toString() ?? '',
        unit: saved.jedinica
      });
    }
    this.ready = true;
    this.setRows(rows);
  }

  search(value: string): void {
    this.query = value;
    this.showResults = true;
    this.queries.next(value.trim());
  }

  retry(): void {
    this.retries.next(this.query.trim());
  }

  add(ingredient: Ingredient): void {
    if (this.selectedIds().has(ingredient.id)) return;
    this.setRows([...this.rows(), { ingredient, quantity: '', unit: ingredient.jedinicaMere }]);
  }

  update(row: IngredientRow, changes: Partial<Pick<IngredientRow, 'quantity' | 'unit'>>): void {
    this.setRows(this.rows().map(item => item === row ? { ...item, ...changes } : item));
  }

  remove(row: IngredientRow): void {
    this.setRows(this.rows().filter(item => item !== row));
  }

  reset(): void {
    this.setRows([]);
    this.search('');
    this.showResults = false;
  }

  private formatMeasure(quantity: number | null, unit: MeasurementUnit): string {
    return quantity === null ? `To taste (${this.units[unit]})` : `${quantity} ${this.units[unit]}`;
  }

  private parseQuantity(value: string): number | null {
    return value.trim() ? Number(value.replace(',', '.')) : null;
  }

  quantityError(row: IngredientRow): string {
    const value = row.quantity.trim();
    if (!value) return row.ingredient.kolicinaOpciona ? '' : 'Quantity is required.';
    if (!/^\d+(?:[.,]\d{1,2})?$/.test(value)) {
      return 'Enter a positive number with up to two decimal places.';
    }
    const number = Number(value.replace(',', '.'));
    return number > 0 && number <= 99999999.99 ? '' : 'Enter a quantity from 0.01 to 99999999.99.';
  }

  private setRows(rows: IngredientRow[]): void {
    this.rows.set(rows);
    if (rows.some(row => this.quantityError(row) || !row.ingredient.dozvoljeneJedinice.includes(row.unit))) {
      this.ingredientsChange.emit(null);
      return;
    }

    this.ingredientsChange.emit(rows.map(row => ({
      namirnicaId: row.ingredient.id,
      kolicina: this.parseQuantity(row.quantity),
      jedinica: row.unit
    })));
  }

  openSuggestion(dialog: HTMLDialogElement): void {
  this.selectedIngredientId = null;
  this.proposedName = '';
  this.explanation = '';
  
  this.suggestionError.set('');
  this.suggestionSuccess.set('');
  this.catalog.set([]);
  this.catalogLoading.set(true);
  
  dialog.showModal();
  
  this.ingredientService.searchIngredients('').pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
    next: ingredients => {
      this.catalog.set(ingredients);
      this.catalogLoading.set(false);
    
      if (!ingredients.length) {
        this.suggestionError.set('No ingredients available.');
      }
    },
    error: () => {
      this.catalogLoading.set(false);
      this.suggestionError.set('Could not load ingredients. Close and try again.');
    }
  });
}

submitSuggestion(dialog: HTMLDialogElement): void {
  if (this.disabled || this.submitting() || this.catalogLoading()) {
    return;
  }

  const name = this.proposedName.trim();

  if (this.selectedIngredientId === null) {
    this.suggestionError.set('Select an ingredient.');
    return;
  }

  if (!name || name.length > 100) {
    this.suggestionError.set('Enter a category name of up to 100 characters.');
    return;
  }

  this.suggestionError.set('');
  this.submitting.set(true);

  this.suggestionService.submit(this.selectedIngredientId, name, this.explanation.trim()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
    next: () => {
      this.submitting.set(false);
      this.suggestionSuccess.set('“' + name + '” was submitted for review.');
      dialog.close();
    },
    error: (error: HttpErrorResponse) => {
      this.submitting.set(false);
      this.suggestionError.set(error.error?.message || 'Could not submit the suggestion. Please try again.');
    }
  });
}


}

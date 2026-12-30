import { englishUiError } from '../../shared/models/utils/ui-messages';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subject, catchError, debounceTime, distinctUntilChanged, of, switchMap, tap } from 'rxjs';

import { IngredientService } from '../../core/services/ingredient.service';
import { PantryService } from '../../core/services/pantry.service';
import { NotificationService } from '../../core/services/notification.service';
import { MeasurementUnit, unitLabels } from '../../shared/models/ingredient.model';
import { PantryIngredientChoice, PantryItem, PantryItemRequest } from '../../shared/models/pantry.model';

@Component({
  selector: 'app-pantry',
  standalone: false,
  templateUrl: './pantry.component.html',
  styleUrl: './pantry.component.scss'
})
export class Pantry implements OnInit {
  private readonly pantryService = inject(PantryService);
  private readonly ingredientsService = inject(IngredientService);
  private readonly notificationService = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);

  readonly items = signal<PantryItem[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly deleting = signal<number | null>(null);
  readonly searching = signal(false);
  readonly suggestions = signal<PantryIngredientChoice[]>([]);
  readonly loadError = signal('');
  readonly formError = signal('');
  readonly notice = signal('');
  readonly searchError = signal('');

  private readonly queryChanges = new Subject<string>();
  readonly labels = unitLabels;
  readonly today = this.localDate(new Date());

  formOpen = false;
  deleteCandidate: PantryItem | null = null;
  editingId: number | null = null;
  ingredientQuery = '';
  selectedIngredient: PantryIngredientChoice | null = null;
  brand = '';
  quantity: number | null = null;
  unit: MeasurementUnit | null = null;
  expiry = '';

  ngOnInit(): void {
    this.loadItems();
    this.queryChanges.pipe(
      debounceTime(250),
      distinctUntilChanged(),
      switchMap(query => {
        if (query.trim().length < 2) {
          this.searching.set(false);
          return of([]);
        }
        this.searching.set(true);
        this.searchError.set('');
        return this.ingredientsService.searchIngredients(query).pipe(
          catchError(() => {
            this.searchError.set('Could not search the ingredient list. Try again.');
            return of([]);
          })
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(results => {
      this.suggestions.set(results);
      this.searching.set(false);
    });
  }

  loadItems(): void {
    this.loading.set(true);
    this.loadError.set('');
    this.pantryService.getMine().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => {
        this.items.set(list);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.loadError.set(error.status === 401 ? 'Please sign in again.' : 'Could not load your pantry.');
      }
    });
  }

  openNew(): void {
    this.resetForm();
    this.formOpen = true;
  }

  edit(item: PantryItem): void {
    this.resetForm();
    this.formOpen = true;
    this.editingId = item.id;
    this.selectedIngredient = {
      id: item.namirnicaId,
      naziv: item.naziv,
      tip: item.tip,
      kolicinaOpciona: item.kolicinaOpciona,
      dozvoljeneJedinice: item.dozvoljeneJedinice
    };
    this.ingredientQuery = item.naziv;
    this.brand = item.brend ?? '';
    this.quantity = item.kolicina;
    this.unit = item.jedinica;
    this.expiry = item.datumIsteka ?? '';
  }

  cancel(): void {
    if (this.saving()) return;
    this.formOpen = false;
    this.resetForm();
  }

  onSearchChange(query: string): void {
    this.ingredientQuery = query;
    this.selectedIngredient = null;
    this.quantity = null;
    this.unit = null;
    this.searchError.set('');
    this.queryChanges.next(query.trim());
  }

  choose(item: PantryIngredientChoice): void {
    this.selectedIngredient = item;
    this.ingredientQuery = item.naziv;
    this.suggestions.set([]);
    this.unit = this.quantity != null ? (item.dozvoljeneJedinice[0] ?? null) : null;
  }

  onQuantityChange(): void {
    if (this.quantity == null && this.selectedIngredient?.kolicinaOpciona) {
      this.unit = null;
    } else if (this.quantity != null && this.selectedIngredient && !this.unit) {
      this.unit = this.selectedIngredient.dozvoljeneJedinice[0] ?? null;
    }
  }

  save(): void {
    if (this.saving()) return;
    this.formError.set('');
    this.notice.set('');
    const ingredient = this.selectedIngredient;
    if (!ingredient) {
      this.formError.set('Choose an ingredient from the suggestions.');
      return;
    }
    if (this.brand.trim().length > 120) {
      this.formError.set('Brand must be 120 characters or fewer.');
      return;
    }
    const hasQuantity = this.quantity != null;
    if (hasQuantity && (!Number.isFinite(this.quantity) || this.quantity! <= 0 ||
          Math.abs(Math.round(this.quantity! * 1000) - this.quantity! * 1000) > 0.000001 ||
          !this.unit || !ingredient.dozvoljeneJedinice.includes(this.unit))) {
      this.formError.set('Enter a valid quantity and unit for this ingredient.');
      return;
    }
    const payload: PantryItemRequest = {
      namirnicaId: ingredient.id,
      brend: this.brand.trim() || null,
      kolicina: hasQuantity ? this.quantity : null,
      jedinica: hasQuantity ? this.unit : null,
      datumIsteka: this.expiry || null
    };
    this.saving.set(true);
    const updating = this.editingId !== null;
    const request = updating
      ? this.pantryService.update(this.editingId!, payload)
      : this.pantryService.create(payload);
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        this.formOpen = false;
        this.resetForm();
        this.notice.set(updating ? 'Pantry item updated.' : 'Pantry item added.');
        this.notificationService.refreshUnreadStatus();
        this.loadItems();
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.formError.set(englishUiError(err.error?.message || err.error?.detail,
          'Could not save this pantry item. Please try again.'));
      }
    });
  }

  requestRemove(item: PantryItem): void {
    if (this.deleting() != null || this.saving()) return;
    this.deleteCandidate = item;
  }

  cancelRemove(): void {
    if (this.deleting() === null) this.deleteCandidate = null;
  }

  confirmRemove(): void {
    const item = this.deleteCandidate;
    if (!item || this.deleting() != null || this.saving()) return;
    this.deleting.set(item.id);
    this.notice.set('');
    this.loadError.set('');
    this.pantryService.delete(item.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.items.update(items => items.filter(entry => entry.id !== item.id));
        this.deleting.set(null);
        this.deleteCandidate = null;
        this.notice.set('Pantry item removed.');
      },
      error: () => {
        this.deleting.set(null);
        this.loadError.set('Could not remove this pantry item.');
      }
    });
  }

  get remainingCount(): number {
    return this.items().filter(item => item.datumIsteka != null && item.datumIsteka >= this.today &&
      item.datumIsteka <= this.plusDays(7)).length;
  }

  expiryStatus(date: string | null): 'expired' | 'soon' | 'none' {
    if (!date) return 'none';
    if (date < this.today) return 'expired';
    if (date <= this.plusDays(7)) return 'soon';
    return 'none';
  }

  private plusDays(days: number): string {
    const date = new Date(`${this.today}T12:00:00`);
    date.setDate(date.getDate() + days);
    return this.localDate(date);
  }

  private localDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private resetForm(): void {
    this.editingId = null;
    this.ingredientQuery = '';
    this.selectedIngredient = null;
    this.brand = '';
    this.quantity = null;
    this.unit = null;
    this.expiry = '';
    this.suggestions.set([]);
    this.searchError.set('');
    this.formError.set('');
    this.queryChanges.next('');
  }
}

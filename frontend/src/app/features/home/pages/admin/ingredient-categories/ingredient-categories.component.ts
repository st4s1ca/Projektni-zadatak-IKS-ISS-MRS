import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component } from '@angular/core';
import { Observable, shareReplay, take } from 'rxjs';
import { AdminColumn } from '../admin-table/admin-table.component';
import { IngredientCategoryService } from '../../../../../core/services/ingredient-category.service';
import { IngredientCategory } from '../../../../../shared/models/ingredient-category.model';

@Component({
  selector: 'app-ingredient-categories',
  standalone: false,
  styleUrl: './ingredient-categories.component.scss',
  templateUrl: './ingredient-categories.component.html',
})
export class IngredientCategories {

  readonly columns: AdminColumn<IngredientCategory>[] = [
  { label: 'Naziv', value: row => row.name },
  ];
  categories$: Observable<IngredientCategory[]>;
  categoryName = '';
  editingId: number | null = null;
  editingCategoryName = '';
  errorMessage = '';
  editErrorMessage = '';

  constructor(
    private readonly categoryService: IngredientCategoryService,
    private readonly changeDetector: ChangeDetectorRef
  ) {
    this.categories$ = this.loadCategories();
  }

  addCategory(): void {
    const name = this.categoryName.trim();
    this.errorMessage = '';

    if (!name) {
      this.errorMessage = 'Naziv kategorije je obavezan.';
      return;
    }

    this.categories$.pipe(take(1)).subscribe({
      next: categories => {
        const exists = categories.some(category =>
          category.name.toLowerCase() === name.toLowerCase()
        );

        if (exists) {
          this.errorMessage = 'Kategorija sa ovim nazivom već postoji.';
          this.changeDetector.markForCheck();
          return;
        }

        this.categoryService.add(name).subscribe({
          next: () => {
            this.categoryName = '';
            this.refreshCategories();
          },
          error: (error: HttpErrorResponse) => {
            this.errorMessage = this.getErrorMessage(
              error, 'Dodavanje kategorije nije uspelo.'
            );
            this.changeDetector.markForCheck();
          }
        });
      },
      error: () => {
        this.errorMessage = 'Učitavanje kategorija nije uspelo.';
        this.changeDetector.markForCheck();
      }
    });
  }

  editCategory(category: IngredientCategory, dialog: HTMLDialogElement): void {
    this.editingId = category.id;
    this.editingCategoryName = category.name;
    this.editErrorMessage = '';
    dialog.showModal();
  }

  saveEdit(dialog: HTMLDialogElement): void {
    const id = this.editingId;
    const name = this.editingCategoryName.trim();
    this.editErrorMessage = '';

    if (id === null) {
      return;
    }

    if (!name) {
      this.editErrorMessage = 'Naziv kategorije je obavezan.';
      return;
    }

    this.categories$.pipe(take(1)).subscribe({
      next: categories => {
        const exists = categories.some(category =>
          category.id !== id &&
          category.name.toLowerCase() === name.toLowerCase()
        );

        if (exists) {
          this.editErrorMessage = 'Kategorija sa ovim nazivom već postoji.';
          this.changeDetector.markForCheck();
          return;
        }

        this.categoryService.update(id, name).subscribe({
          next: () => {
            dialog.close();
            this.cancelEdit();
            this.refreshCategories();
          },
          error: (error: HttpErrorResponse) => {
            this.editErrorMessage = this.getErrorMessage(
              error, 'Izmena kategorije nije uspela.'
            );
            this.changeDetector.markForCheck();
          }
        });
      },
      error: () => {
        this.editErrorMessage = 'Učitavanje kategorija nije uspelo.';
        this.changeDetector.markForCheck();
      }
    });
  }

  deleteCategory(category: IngredientCategory): void {
    const confirmed = window.confirm(
      `Da li ste sigurni da želite da obrišete kategoriju "${category.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';

    this.categoryService.delete(category.id).subscribe({
      next: () => {
        if (this.editingId === category.id) {
          this.cancelEdit();
        }

        this.refreshCategories();
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage = this.getErrorMessage(
          error, 'Brisanje kategorije nije uspelo.'
        );
        this.changeDetector.markForCheck();
      }
    });
  }

  cancelEdit(): void {
    this.editingId = null;
    this.editingCategoryName = '';
    this.editErrorMessage = ''; 
  }

  private loadCategories(): Observable<IngredientCategory[]> {
    return this.categoryService.getAll().pipe(
      shareReplay({ bufferSize: 1, refCount: true })
    );
  }

  private refreshCategories(): void {
    this.categories$ = this.loadCategories();
    this.changeDetector.markForCheck();
  }

  private getErrorMessage(error: HttpErrorResponse, fallback: string): string {
    const message = error.error?.error;
    return typeof message === 'string' ? message : fallback;
  }
}

import { Component } from '@angular/core';
import { Observable, take } from 'rxjs';

import { IngredientCategoryService } from '../../../../../core/services/ingredient-category.service';
import { IngredientCategory } from '../../../../../shared/models/ingredient-category.model';

@Component({
  selector: 'app-ingredient-categories',
  standalone: false,
  styleUrl: './ingredient-categories.component.scss',
  templateUrl: './ingredient-categories.component.html',
})
export class IngredientCategories {

  categories$: Observable<IngredientCategory[]>;

  categoryName = '';

  editingId: number | null = null;
  editingCategoryName = '';
  isEditModalOpen = false;

  errorMessage = '';
  editErrorMessage = '';

  constructor(private categoryService: IngredientCategoryService) {
    this.categories$ = this.categoryService.getAll();
  }

  addCategory(): void {
    const name = this.categoryName.trim();

    if (!name) {
      this.errorMessage = 'Naziv kategorije je obavezan.';
      return;
    }

    this.categories$.pipe(take(1)).subscribe(categories => {
      const exists = categories.some(category =>
        category.name.toLowerCase() === name.toLowerCase()
      );

      if (exists) {
        this.errorMessage = 'Kategorija sa ovim nazivom već postoji.';
        return;
      }

      this.categoryService.add(name);
      this.categoryName = '';
      this.errorMessage = '';
    });
  }

  editCategory(category: IngredientCategory): void {
    this.editingId = category.id;
    this.editingCategoryName = category.name;
    this.editErrorMessage = '';
    this.isEditModalOpen = true;
  }

  saveEdit(): void {
    const name = this.editingCategoryName.trim();

    if (!name) {
      this.editErrorMessage = 'Naziv kategorije je obavezan.';
      return;
    }

    this.categories$.pipe(take(1)).subscribe(categories => {
      const exists = categories.some(category =>
        category.name.toLowerCase() === name.toLowerCase() &&
        category.id !== this.editingId
      );

      if (exists) {
        this.editErrorMessage = 'Kategorija sa ovim nazivom već postoji.';
        return;
      }

      if (this.editingId !== null) {
        this.categoryService.update(this.editingId, name);
      }

      this.cancelEdit();
    });
  }

  deleteCategory(category: IngredientCategory): void {
    const confirmed = window.confirm(
      `Da li ste sigurni da želite da obrišete kategoriju "${category.name}"?`
    );

    if (confirmed) {
      this.categoryService.delete(category.id);

      if (this.editingId === category.id) {
        this.cancelEdit();
      }
    }
  }

  cancelEdit(): void {
    this.editingId = null;
    this.editingCategoryName = '';
    this.editErrorMessage = '';
    this.isEditModalOpen = false;
  }
}

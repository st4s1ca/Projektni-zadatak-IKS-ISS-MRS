import { Component } from '@angular/core';
import { take } from 'rxjs/operators';
import { IngredientCategoryService } from '../../../../../core/services/ingredient-category.service';
import { IngredientCategory } from '../../../../../shared/models/ingredient-category.model';

@Component({
  selector: 'app-ingredient-categories',
  standalone: false,
  styleUrl: './ingredient-categories.component.scss',
  templateUrl: './ingredient-categories.component.html',
})


export class IngredientCategories {

  categories$;
  categoryName = '';
  editingId: number | null = null;
  errorMessage = '';

  constructor(private categoryService: IngredientCategoryService) {
    this.categories$ = this.categoryService.getAll();
  }

  saveCategory(): void {
    const name = this.categoryName.trim();

    if (!name) {
      this.errorMessage = 'Naziv kategorije je obavezan.';
      return;
    }

    this.categories$.pipe(take(1)).subscribe(categories => {
      const exists = categories.some(category =>
        category.name.toLowerCase() === name.toLowerCase() &&
        category.id !== this.editingId
      );

      if (exists) {
        this.errorMessage = 'Ovo ime kategorije vec postoji.';
        return;
      }

      if (this.editingId !== null) {
        this.categoryService.update(this.editingId, name);
      } else {
        this.categoryService.add(name);
      }

      this.cancelEdit();
    });
  }

  editCategory(category: IngredientCategory): void {
    this.editingId = category.id;
    this.categoryName = category.name;
    this.errorMessage = '';
  }

  deleteCategory(category: IngredientCategory): void {
    const confirmed = window.confirm(
      `Da li sigurno zelite obrisati ovu kategoriju?`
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
    this.categoryName = '';
    this.errorMessage = '';
  }
}

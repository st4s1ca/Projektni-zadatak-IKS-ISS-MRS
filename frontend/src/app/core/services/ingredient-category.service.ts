
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { IngredientCategory } from '../../shared/models/ingredient-category.model';

@Injectable({
  providedIn: 'root'
})
export class IngredientCategoryService {

  //privremeni mock objekti dok se backend ne poveze
  private categories: IngredientCategory[] = [
    { id: 1, name: 'voce' },
    { id: 2, name: 'povrce' },
    { id: 3, name: 'meso i mesne preradjevine' },
    { id: 4, name: 'mlecni proizvodi' },
    { id: 5, name: 'zitarice' },
    { id: 6, name: 'zacini' }
  ];

  private categoriesSubject =
    new BehaviorSubject<IngredientCategory[]>(this.categories);

  categories$: Observable<IngredientCategory[]> =
    this.categoriesSubject.asObservable();

  getAll(): Observable<IngredientCategory[]> {
    return this.categories$;
  }

  add(name: string): void {
    const category: IngredientCategory = {
      id: Math.max(0, ...this.categories.map(c => c.id)) + 1,
      name: name.trim()
    };

    this.categories = [...this.categories, category];
    this.categoriesSubject.next(this.categories);
  }

  update(id: number, name: string): void {
    this.categories = this.categories.map(category =>
      category.id === id
        ? { ...category, name: name.trim() }
        : category
    );

    this.categoriesSubject.next(this.categories);
  }

  delete(id: number): void {
    this.categories = this.categories.filter(
      category => category.id !== id
    );

    this.categoriesSubject.next(this.categories);
  }
}

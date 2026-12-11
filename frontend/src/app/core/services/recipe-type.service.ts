import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { forkJoin, map, Observable, throwError } from 'rxjs';

import {
  RecipeType,
  RecipeTypeGroup,
} from '../../shared/models/recipe-type.model';

type RecipeTypeDto = Pick<RecipeType, 'id' | 'name'>;

@Injectable({
  providedIn: 'root',
})
export class RecipeTypeService {
  private readonly apiUrl = 'http://localhost:8080/api/admin';

  private readonly paths: Record<RecipeTypeGroup, string> = {
    meal: 'meal-types',
    dish: 'dish-types',
    diet: 'diet-types',
  };

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<RecipeType[]> {
    return forkJoin({
      meals: this.http.get<RecipeTypeDto[]>(this.urlFor('meal')),
      dishes: this.http.get<RecipeTypeDto[]>(this.urlFor('dish')),
      diets: this.http.get<RecipeTypeDto[]>(this.urlFor('diet')),
    }).pipe(
      map(({ meals, dishes, diets }): RecipeType[] => [
        ...meals.map((item): RecipeType => ({ ...item, group: 'meal' })),
        ...dishes.map((item): RecipeType => ({ ...item, group: 'dish' })),
        ...diets.map((item): RecipeType => ({ ...item, group: 'diet' })),
      ]),
    );
  }

  save(
    group: RecipeTypeGroup,
    rawName: string,
    editingId: RecipeType['id'] | null,
  ): Observable<RecipeTypeDto> {
    const name = rawName.trim();

    if (!name) {
      return throwError(() => new Error('Naziv tipa je obavezan.'));
    }

    const url = this.urlFor(group);

    if (editingId === null) {
      return this.http.post<RecipeTypeDto>(url, { name });
    }

    return this.http.put<RecipeTypeDto>(`${url}/${editingId}`, { name });
  }

  delete(type: RecipeType): Observable<void> {
    return this.http.delete<void>(`${this.urlFor(type.group)}/${type.id}`);
  }

  private urlFor(group: RecipeTypeGroup): string {
    return `${this.apiUrl}/${this.paths[group]}`;
  }
}
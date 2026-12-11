import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { IngredientCategory } from '../../shared/models/ingredient-category.model';

@Injectable({
  providedIn: 'root'
})
export class IngredientCategoryService {
  private readonly apiUrl = 'http://localhost:8080/api/admin/ingredient-categories';

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<IngredientCategory[]> {
    return this.http.get<IngredientCategory[]>(this.apiUrl);
  }

  add(name: string): Observable<IngredientCategory> {
    return this.http.post<IngredientCategory>(this.apiUrl, { name });
  }

  update(id: number, name: string): Observable<IngredientCategory> {
    return this.http.put<IngredientCategory>(`${this.apiUrl}/${id}`, { name });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
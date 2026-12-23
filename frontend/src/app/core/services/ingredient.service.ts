import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Ingredient } from '../../shared/models/ingredient.model';

@Injectable({ providedIn: 'root' })
export class IngredientService {
  private readonly apiUrl = 'http://localhost:8080/api/ingredients';

  constructor(private readonly http: HttpClient) {}

  searchIngredients(query: string): Observable<Ingredient[]> {
    return this.http.get<Ingredient[]>(this.apiUrl, {
      params: { query: query.trim() }
    });
  }
}

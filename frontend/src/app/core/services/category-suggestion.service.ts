import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import {
  CategorySuggestion
} from '../../shared/models/category-suggestion.model';

@Injectable({
  providedIn: 'root',
})
export class CategorySuggestionService {

  private readonly apiUrl =
    'http://localhost:8080/api/admin/category-suggestions';

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<CategorySuggestion[]> {
    return this.http.get<CategorySuggestion[]>(this.apiUrl);
  }

  accept(id: string): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(
      `${this.apiUrl}/${id}/accept`,
      {}
    );
  }

  reject(id: string): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(
      `${this.apiUrl}/${id}/reject`,
      {}
    );
  }

  proposeAlternative(
    id: string,
    categoryId: number
  ): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(
      `${this.apiUrl}/${id}/alternative/${categoryId}`,
      {}
    );
  }
}
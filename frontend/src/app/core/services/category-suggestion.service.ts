import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { CategorySuggestion } from '../../shared/models/category-suggestion.model';

@Injectable({
  providedIn: 'root',
})
export class CategorySuggestionService {

  private readonly apiUrl = 'http://localhost:8080/api/admin/category-suggestions';
  private readonly userApiUrl = 'http://localhost:8080/api/category-suggestions';

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<CategorySuggestion[]> {
    return this.http.get<CategorySuggestion[]>(this.apiUrl);
  }

  submit(ingredientId: number, proposedName: string, explanation: string): Observable<CategorySuggestion> {
    return this.http.post<CategorySuggestion>(this.userApiUrl, { ingredientId, proposedName, explanation });
  }

  accept(id: string): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(`${this.apiUrl}/${id}/accept`, {});
  }

  reject(id: string): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(`${this.apiUrl}/${id}/reject`, {});
  }

  proposeAlternative(id: string, categoryId: number): Observable<CategorySuggestion> {
    return this.http.put<CategorySuggestion>(`${this.apiUrl}/${id}/alternative/${categoryId}`, {});
  }
}
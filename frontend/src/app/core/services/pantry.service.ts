import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PantryItem, PantryItemRequest } from '../../shared/models/pantry.model';

@Injectable({ providedIn: 'root' })
export class PantryService {
  private readonly url = 'http://localhost:8080/api/pantry';

  constructor(private readonly http: HttpClient) {}

  getMine(): Observable<PantryItem[]> {
    return this.http.get<PantryItem[]>(this.url);
  }

  create(payload: PantryItemRequest): Observable<PantryItem> {
    return this.http.post<PantryItem>(this.url, payload);
  }

  update(id: number, payload: PantryItemRequest): Observable<PantryItem> {
    return this.http.put<PantryItem>(`${this.url}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

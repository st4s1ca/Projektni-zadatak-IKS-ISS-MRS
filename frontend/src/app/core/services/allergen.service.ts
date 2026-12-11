import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

import { Allergen } from '../../shared/models/allergen.model';

@Injectable({
  providedIn: 'root',
})
export class AllergenService {
  private readonly apiUrl = 'http://localhost:8080/api/admin/allergens';

  constructor(private readonly http: HttpClient){}

  getAll(): Observable<Allergen[]> {
    return this.http.get<Allergen[]>(this.apiUrl);
  }

  add(name: string): Observable<Allergen> {
    return this.http.post<Allergen>(this.apiUrl, { name });
  }

  update(id: number, name: string): Observable<Allergen> {
    return this.http.put<Allergen>(`${this.apiUrl}/${id}`, { name });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
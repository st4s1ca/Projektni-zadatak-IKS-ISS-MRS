import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ReceptResponse {
  id: number;
  naziv: string;
  trajanjePripremeMinuti: number;
  imageUrl: string | null;
  brojPorcija: number | null;
  regionAutora: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class RecipeService {

  private readonly apiUrl = 'http://localhost:8080/api/recipes';

  constructor(private http: HttpClient) {}

  getAll(): Observable<ReceptResponse[]> {
    return this.http.get<ReceptResponse[]>(this.apiUrl);
  }

  getById(id: number): Observable<ReceptResponse> {
    return this.http.get<ReceptResponse>(`${this.apiUrl}/${id}`);
  }
}
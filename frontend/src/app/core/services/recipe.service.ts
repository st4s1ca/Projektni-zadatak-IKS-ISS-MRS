
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ReceptResponse {
  id: number;
  naziv: string;
  trajanjePripremeMinuti: number;
  imageUrl: string | null;
  brojPorcija: number | null;
  korisnickoImeAutora?: string | null;
  regionAutora: string | null;
  prosecnaOcena?: number;
  brojOcena?: number;
  opis?: string | null;
  autorId?: string | null;
  tipJelaId?: number | null;
  tipObrokaId?: number | null;
  tipIshraneId?: number | null;
}

export interface KreiranjeReceptaRequest {
  naziv: string;
  opis: string | null;
  brojPorcija: number;
  trajanjePripremeMinuti: number;
  regionAutora: string | null;
  tipJelaId: number;
  tipObrokaId: number;
  tipIshraneId: number;
}

export interface OcenaRezimeResponse {
  prosecnaOcena: number;
  brojOcena: number;
  mojaOcena: number | null;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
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

  searchRecipes(
    query: string,
    page: number = 0
  ): Observable<PageResponse<ReceptResponse>> {
    return this.http.get<PageResponse<ReceptResponse>>(
      `${this.apiUrl}/search`,
      {
        params: {
          query: query,
          page: page.toString()
        }
      }
    );
  }

  createRecipe(
    data: KreiranjeReceptaRequest
  ): Observable<ReceptResponse> {
    return this.http.post<ReceptResponse>(
      this.apiUrl,
      data
    );
  }

  getRatingSummary(
    recipeId: number
  ): Observable<OcenaRezimeResponse> {
    return this.http.get<OcenaRezimeResponse>(
      `${this.apiUrl}/${recipeId}/ratings`
    );
  }

  rateRecipe(
    recipeId: number,
    rating: number
  ): Observable<OcenaRezimeResponse> {
    return this.http.put<OcenaRezimeResponse>(
      `${this.apiUrl}/${recipeId}/ratings/me`,
      { ocena: rating }
    );
  }
}

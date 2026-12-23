
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Allergen } from '../../shared/models/allergen.model';
import {
  RecipeIngredientRequest,
  RecipeIngredientResponse
} from '../../shared/models/ingredient.model';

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

export interface ReceptDetaljiResponse extends ReceptResponse {
  autorId: string;
  opis: string | null;
  brojPorcija: number;
  sastojci: RecipeIngredientResponse[];
  alergeni: Allergen[];
}

export interface IzmenaReceptaRequest {
  naziv: string;
  opis: string | null;
  brojPorcija: number;
  trajanjePripremeMinuti: number;
  regionAutora: string | null;
  tipJelaId?: number;
  tipObrokaId?: number;
  tipIshraneId?: number;
  sastojci: RecipeIngredientRequest[];
}

export interface KreiranjeReceptaRequest extends IzmenaReceptaRequest {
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

  getByAuthorId(autorId: string): Observable<ReceptResponse[]> {
    return this.http.get<ReceptResponse[]>(this.apiUrl, { params: { autorId } });
  }

  getById(id: number): Observable<ReceptDetaljiResponse> {
    return this.http.get<ReceptDetaljiResponse>(`${this.apiUrl}/${id}`);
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
  ): Observable<ReceptDetaljiResponse> {
    return this.http.post<ReceptDetaljiResponse>(
      this.apiUrl,
      data
    );
  }

  updateRecipe(id: number, data: IzmenaReceptaRequest): Observable<ReceptDetaljiResponse> {
    return this.http.put<ReceptDetaljiResponse>(`${this.apiUrl}/${id}`, data);
  }

  deleteRecipe(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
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

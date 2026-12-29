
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

interface DodatniPodaci {
  drzava: string | null;
  regionPorekla: string | null;
  grad: string | null;
  sirina: number | null;
  duzina: number | null;
  prica: string | null;
  videoLink: string | null;
}

export interface ReceptFajlovi {
  glavna?: File;
  fotografije: File[];
  video?: File;
}

export interface ReceptDetaljiResponse extends ReceptResponse, DodatniPodaci {
  fotografije: string[];
  videoUrl: string | null;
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
  dodaci?: DodatniPodaci & {
    ukloniGlavnu: boolean;
    fotografije: (string | null)[];
    ukloniVideo: boolean;
  };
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

  private recipeBody(data: IzmenaReceptaRequest, files?: ReceptFajlovi): IzmenaReceptaRequest | FormData {
    if (!files || (!files.glavna && !files.video && !files.fotografije.length)) return data;
    const body = new FormData();
    body.append('recept', new Blob([JSON.stringify(data)], { type: 'application/json' }));
    if (files.glavna) body.append('glavna', files.glavna);
    for (const photo of files.fotografije) body.append('fotografije', photo);
    if (files.video) body.append('video', files.video);
    return body;
  }

  createRecipe(
    data: KreiranjeReceptaRequest,
    files?: ReceptFajlovi
  ): Observable<ReceptDetaljiResponse> {
    return this.http.post<ReceptDetaljiResponse>(
      this.apiUrl,
      this.recipeBody(data, files)
    );
  }

  updateRecipe(id: number, data: IzmenaReceptaRequest, files?: ReceptFajlovi): Observable<ReceptDetaljiResponse> {
    return this.http.put<ReceptDetaljiResponse>(`${this.apiUrl}/${id}`, this.recipeBody(data, files));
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

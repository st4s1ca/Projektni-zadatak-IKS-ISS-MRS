
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ProfileResponse } from '../../shared/models/profile.model';

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private readonly apiUrl = 'http://localhost:8080/api/profiles';

  constructor(private http: HttpClient) {}

  getById(id: string): Observable<ProfileResponse> {
    return this.http.get<ProfileResponse>(`${this.apiUrl}/${id}`);
  }
}

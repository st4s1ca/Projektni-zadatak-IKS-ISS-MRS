import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  ProfileResponse,
  ProfileUpdateRequest
} from '../../shared/models/profile.model';

export interface PasswordChangeRequest {
  trenutnaLozinka: string;
  novaLozinka: string;
  potvrdaNoveLozinke: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private readonly apiUrl = 'http://localhost:8080/api/profiles';

  constructor(private http: HttpClient) {}

  getById(id: string): Observable<ProfileResponse> {
    return this.http.get<ProfileResponse>(
      `${this.apiUrl}/${id}`
    );
  }

  updateMyProfile(
    data: ProfileUpdateRequest
  ): Observable<ProfileResponse> {

    return this.http.put<ProfileResponse>(
      `${this.apiUrl}/me`,
      data
    );
  }

  changeMyPassword(
    data: PasswordChangeRequest
  ): Observable<void> {
    return this.http.put<void>(
      `${this.apiUrl}/me/password`,
      data
    );
  }

  uploadProfilePhoto(
    file: File
  ): Observable<ProfileResponse> {

    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ProfileResponse>(
      `${this.apiUrl}/me/photo`,
      formData
    );
  }
}
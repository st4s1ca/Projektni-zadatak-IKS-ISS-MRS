
import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  RegistrationErrors,
  ResetPasswordRequest
} from '../../shared/models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl = 'http://localhost:8080/api/auth';
  private readonly storageKey = 'cuisinecruise_auth';

  private readonly userState =
    signal<LoginResponse | null>(this.restoreSession());

  readonly currentUser = this.userState.asReadonly();

  constructor(private http: HttpClient) {}

  login(data: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      data
    ).pipe(
      tap(response => {
        localStorage.setItem(
          this.storageKey,
          JSON.stringify(response)
        );

        this.userState.set(response);
      })
    );
  }

  checkAvailability(
    field: 'korisnickoIme' | 'email',
    value: string
  ): Observable<RegistrationErrors> {
    return this.http.post<RegistrationErrors>(
      `${this.apiUrl}/availability`, { [field]: value }
    );
  }

  register(data: RegisterRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/register`, data);
  }

  activate(token: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/activate`, { token });
  }

  forgotPassword(email: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/forgot-password`, { email });
  }

  resetPassword(data: ResetPasswordRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/reset-password`, data);
  }

  getToken(): string | null {
    const user = this.userState();

    if (!user) {
      return null;
    }

    if (this.isTokenExpired(user.token)) {
      this.logout();
      return null;
    }

    return user.token;
  }

  isAuthenticated(): boolean {
    return this.getToken() !== null;
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.userState.set(null);
  }

  private restoreSession(): LoginResponse | null {
    const saved = localStorage.getItem(this.storageKey);

    if (!saved) {
      return null;
    }

    try {
      const user = JSON.parse(saved) as LoginResponse;

      if (!user.token || this.isTokenExpired(user.token)) {
        localStorage.removeItem(this.storageKey);
        return null;
      }

      return user;

    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }

  private isTokenExpired(token: string): boolean {
    try {
      const payloadPart = token.split('.')[1];

      if (!payloadPart) {
        return true;
      }

      const payload = JSON.parse(
        atob(
          payloadPart
            .replace(/-/g, '+')
            .replace(/_/g, '/')
        )
      );

      return typeof payload.exp !== 'number' ||
        payload.exp * 1000 <= Date.now();

    } catch {
      return true;
    }
  }
}

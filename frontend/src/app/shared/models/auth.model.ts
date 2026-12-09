
export interface LoginRequest {
  korisnickoIme: string;
  lozinka: string;
}

export type UserRole = 'USER' | 'ADMIN';

export interface LoginResponse {
  token: string;
  tokenType: string;
  korisnikId: string;
  korisnickoIme: string;
  uloga: UserRole;
}

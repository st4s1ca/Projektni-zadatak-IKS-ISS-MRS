
export interface LoginRequest {
  korisnickoIme: string;
  lozinka: string;
}

export interface RegisterRequest extends LoginRequest {
  email: string;
  potvrdaLozinke: string;
}

export type RegistrationErrors = Partial<Record<keyof RegisterRequest, string>>;

export interface ResetPasswordRequest {
  token: string;
  novaLozinka: string;
  potvrdaNoveLozinke: string;
}

export type ResetPasswordErrors = Partial<Record<keyof ResetPasswordRequest, string>>;

export type UserRole = 'USER' | 'ADMIN';

export interface LoginResponse {
  token: string;
  tokenType: string;
  korisnikId: string;
  korisnickoIme: string;
  uloga: UserRole;
}


export interface ProfileResponse {
  id: string;
  korisnickoIme: string;
  fotografija: string | null;
  region: string;
  biografija: string | null;
  brojObjavljenihRecepata: number;
}

export interface ProfileUpdateRequest {
  region: string;
  biografija: string | null;
}


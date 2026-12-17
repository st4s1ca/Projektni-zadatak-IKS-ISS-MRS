export interface RecipeCommentPhoto {
  id: number;
  url: string;
}

export interface RecipeComment {
  id: number;
  roditeljId: number | null;
  korisnikId: string;
  korisnickoIme: string;
  tekst: string;
  datumKreiranja: string;
  datumIzmene: string | null;
  obrisan: boolean;
  fotografije: RecipeCommentPhoto[];
  odgovori: RecipeComment[];
}

export type CommentSort = 'newest' | 'oldest';

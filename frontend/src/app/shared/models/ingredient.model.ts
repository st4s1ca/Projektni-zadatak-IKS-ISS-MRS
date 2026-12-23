import { Allergen } from './allergen.model';

export type IngredientType = 'GENERICKA' | 'BRENDIRANA';
export type MeasurementUnit = 'GRAM' | 'KILOGRAM' | 'MILILITAR' | 'LITAR' | 'KOMAD';

export const unitLabels: Record<MeasurementUnit, string> = {
  GRAM: 'g',
  KILOGRAM: 'kg',
  MILILITAR: 'ml',
  LITAR: 'l',
  KOMAD: 'pcs'
};

export interface Ingredient {
  id: number;
  naziv: string;
  kategorijaId: number;
  nazivKategorije: string;
  jedinicaMere: MeasurementUnit;
  dozvoljeneJedinice: MeasurementUnit[];
  tip: IngredientType;
  kolicinaOpciona: boolean;
  alergeni: Allergen[];
}

export interface RecipeIngredientRequest {
  namirnicaId: number;
  kolicina: number | null;
  jedinica: MeasurementUnit;
}

export interface RecipeIngredientResponse extends RecipeIngredientRequest {
  naziv: string;
  tip: IngredientType;
  kolicinaOpciona: boolean;
}

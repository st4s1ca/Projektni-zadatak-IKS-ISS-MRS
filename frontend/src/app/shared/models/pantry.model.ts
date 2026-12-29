import { IngredientType, MeasurementUnit } from './ingredient.model';

export interface PantryItem {
  id: number;
  namirnicaId: number;
  naziv: string;
  tip: IngredientType;
  kolicinaOpciona: boolean;
  dozvoljeneJedinice: MeasurementUnit[];
  brend: string | null;
  kolicina: number | null;
  jedinica: MeasurementUnit | null;
  datumIsteka: string | null;
}

export interface PantryItemRequest {
  namirnicaId: number;
  brend: string | null;
  kolicina: number | null;
  jedinica: MeasurementUnit | null;
  datumIsteka: string | null;
}

export interface PantryIngredientChoice {
  id: number;
  naziv: string;
  tip: IngredientType;
  kolicinaOpciona: boolean;
  dozvoljeneJedinice: MeasurementUnit[];
}

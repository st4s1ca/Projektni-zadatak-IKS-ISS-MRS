export type RecipeTypeGroup = 'meal' | 'dish' | 'diet';

export interface RecipeType {
  id: number;
  name: string;
  group: RecipeTypeGroup;
}
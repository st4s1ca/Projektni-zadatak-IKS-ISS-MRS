export type RecipeTypeGroup = 'meal' | 'dish' | 'diet';

export type RecipeType =
  | { group: 'meal'; id: string; name: string }
  | { group: 'dish'; id: string; name: string }
  | { group: 'diet'; id: number; name: string };
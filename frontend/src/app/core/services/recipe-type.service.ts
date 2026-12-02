import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

import {
  RecipeType,
  RecipeTypeGroup,
} from '../../shared/models/recipe-type.model';

const mealNames = [
  'Predjelo', 'Doručak', 'Ručak', 'Večera',
  'Glavno jelo', 'Salata', 'Dezert', 'Piće',
];

const dishNames = [
  'Supa', 'Burger', 'Rižoto', 'Testenina',
  'Pica', 'Sendvič', 'Torta', 'Čorba', 'Salata',
  'Jelo od mesa', 'Jelo od ribe', 'Jelo od povrća',
  'Pekarski proizvod', 'Kolač', 'Palačinke',
];

const dietNames = [
  'Vegetarijanska', 'Veganska', 'Pesketarijanska',
  'Posna', 'Mrsna', 'Hrono',
];

@Injectable({
  providedIn: 'root',
})
export class RecipeTypeService {
  private readonly types = new BehaviorSubject<RecipeType[]>([
    ...mealNames.map((name, index): RecipeType => ({
      group: 'meal', id: `meal-${index + 1}`, name,
    })),
    ...dishNames.map((name, index): RecipeType => ({
      group: 'dish', id: `dish-${index + 1}`, name,
    })),
    ...dietNames.map((name, index): RecipeType => ({
      group: 'diet', id: index + 1, name,
    })),
  ]);

  private nextId = Math.max(
    mealNames.length,
    dishNames.length,
    dietNames.length
  ) + 1;

  getAll(): Observable<RecipeType[]> {
    return this.types.asObservable();
  }

  save(
    group: RecipeTypeGroup,
    rawName: string,
    editingId: RecipeType['id'] | null
  ): string | null {
    const name = rawName.trim();
    const types = this.types.value;

    if (!name) {
      return 'Naziv tipa je obavezan.';
    }

    const duplicate = types.some(type =>
      type.group === group &&
      type.id !== editingId &&
      type.name.toLowerCase() === name.toLowerCase()
    );

    if (duplicate) {
      return 'Tip sa ovim nazivom već postoji u ovoj grupi.';
    }

    if (editingId !== null) {
      const current = types.find(type =>
        type.group === group && type.id === editingId
      );

      if (!current) {
        return 'Izabrani tip više nije dostupan.';
      }

      this.types.next(types.map(type =>
        type === current ? { ...type, name } : type
      ));
      return null;
    }

    const id = this.nextId++;
    const newType: RecipeType = group === 'diet'
      ? { group, id, name }
      : { group, id: `${group}-${id}`, name };

    this.types.next([...types, newType]);
    return null;
  }

  delete(typeToDelete: RecipeType): void {
    this.types.next(this.types.value.filter(type =>
      type.group !== typeToDelete.group || type.id !== typeToDelete.id
    ));
  }
}
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

import { Allergen } from '../../shared/models/allergen.model';

@Injectable({
  providedIn: 'root',
})
export class AllergenService {
  private readonly allergens = new BehaviorSubject<Allergen[]>([
    { id: 1, name: 'Kikiriki' },
    { id: 2, name: 'Morski plodovi' },
    { id: 3, name: 'Gluten' },
    { id: 4, name: 'Soja' }
  ]);

  private nextId = 5;

  getAll(): Observable<Allergen[]> {
    return this.allergens.asObservable();
  }

  add(name: string): void {
    const allergen: Allergen = {
      id: this.nextId++,
      name,
    };

    this.allergens.next([...this.allergens.value, allergen]);
  }

  update(id: number, name: string): void {
    const updatedAllergens = this.allergens.value.map(allergen =>
      allergen.id === id ? { ...allergen, name } : allergen
    );

    this.allergens.next(updatedAllergens);
  }

  delete(id: number): void {
    const remainingAllergens = this.allergens.value.filter(
      allergen => allergen.id !== id
    );

    this.allergens.next(remainingAllergens);
  }
}
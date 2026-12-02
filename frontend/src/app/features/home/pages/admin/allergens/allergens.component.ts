import { Component } from '@angular/core';
import { Observable, take } from 'rxjs';

import { AllergenService } from '../../../../../core/services/allergen.service';
import { Allergen } from '../../../../../shared/models/allergen.model';

@Component({
  selector: 'app-allergens',
  standalone: false,
  styleUrl: './allergens.component.scss',
  templateUrl: './allergens.component.html',
})
export class Allergens {
  readonly allergens$: Observable<Allergen[]>;

  allergenName = '';
  errorMessage = '';

  editingId: number | null = null;
  editingAllergenName = '';
  editErrorMessage = '';

  constructor(private readonly allergenService: AllergenService) {
    this.allergens$ = this.allergenService.getAll();
  }

  addAllergen(): void {
    const name = this.allergenName.trim();

    if (!name) {
      this.errorMessage = 'Naziv alergena je obavezan.';
      return;
    }

    this.allergens$.pipe(take(1)).subscribe(allergens => {
      const exists = allergens.some(
        allergen => allergen.name.toLowerCase() === name.toLowerCase()
      );

      if (exists) {
        this.errorMessage = 'Alergen sa ovim nazivom već postoji.';
        return;
      }

      this.allergenService.add(name);
      this.allergenName = '';
      this.errorMessage = '';
    });
  }

  editAllergen(allergen: Allergen, dialog: HTMLDialogElement): void {
    this.editingId = allergen.id;
    this.editingAllergenName = allergen.name;
    this.editErrorMessage = '';
    dialog.showModal();
  }

  saveEdit(dialog: HTMLDialogElement): void {
    const id = this.editingId;

    if (id === null) {
      return;
    }

    const name = this.editingAllergenName.trim();

    if (!name) {
      this.editErrorMessage = 'Naziv alergena je obavezan.';
      return;
    }

    this.allergens$.pipe(take(1)).subscribe(allergens => {
      const exists = allergens.some(
        allergen =>
          allergen.id !== id &&
          allergen.name.toLowerCase() === name.toLowerCase()
      );

      if (exists) {
        this.editErrorMessage = 'Alergen sa ovim nazivom već postoji.';
        return;
      }

      this.allergenService.update(id, name);
      dialog.close();
    });
  }

  deleteAllergen(allergen: Allergen): void {
    const confirmed = window.confirm(
      `Da li ste sigurni da želite da obrišete alergen "${allergen.name}"?`
    );

    if (confirmed) {
      this.allergenService.delete(allergen.id);
    }
  }

  resetEdit(): void {
    this.editingId = null;
    this.editingAllergenName = '';
    this.editErrorMessage = '';
  }
}
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component } from '@angular/core';
import { Observable, shareReplay, take } from 'rxjs';
import { AdminColumn } from '../admin-table/admin-table.component';
import { AllergenService } from '../../../../../core/services/allergen.service';
import { Allergen } from '../../../../../shared/models/allergen.model';

@Component({
  selector: 'app-allergens',
  standalone: false,
  styleUrl: './allergens.component.scss',
  templateUrl: './allergens.component.html',
})
export class Allergens {

  readonly columns: AdminColumn<Allergen>[] = [
  { label: 'Naziv', value: row => row.name },
  ];

  allergens$: Observable<Allergen[]>;

  allergenName = '';
  errorMessage = '';
  listErrorMessage = '';

  editingId: number | null = null;
  editingAllergenName = '';
  editErrorMessage = '';

  constructor(
    private readonly allergenService: AllergenService,
    private readonly changeDetector: ChangeDetectorRef
  ) {
    this.allergens$ = this.loadAllergens();
  }

  addAllergen(): void {
    const name = this.allergenName.trim();
    this.errorMessage = '';

    if (!name) {
      this.errorMessage = 'Naziv alergena je obavezan.';
      return;
    }

    this.allergens$.pipe(take(1)).subscribe({
      next: allergens => {
        const exists = allergens.some(
          allergen => allergen.name.toLowerCase() === name.toLowerCase()
        );

        if (exists) {
          this.errorMessage = 'Alergen sa ovim nazivom već postoji.';
          this.changeDetector.markForCheck();
          return;
        }

        this.allergenService.add(name).subscribe({
          next: () => {
            this.allergenName = '';
            this.refreshAllergens();
          },
          error: (error: HttpErrorResponse) => {
            this.errorMessage = this.getErrorMessage(
              error, 'Dodavanje alergena nije uspelo.'
            );
            this.changeDetector.markForCheck();
          }
        });
      },
      error: () => {
        this.errorMessage = 'Učitavanje alergena nije uspelo.';
        this.changeDetector.markForCheck();
      }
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
    const name = this.editingAllergenName.trim();
    this.editErrorMessage = '';

    if (id === null) {
      return;
    }

    if (!name) {
      this.editErrorMessage = 'Naziv alergena je obavezan.';
      return;
    }

    this.allergens$.pipe(take(1)).subscribe({
      next: allergens => {
        const exists = allergens.some(
          allergen =>
            allergen.id !== id &&
            allergen.name.toLowerCase() === name.toLowerCase()
        );

        if (exists) {
          this.editErrorMessage = 'Alergen sa ovim nazivom već postoji.';
          this.changeDetector.markForCheck();
          return;
        }

        this.allergenService.update(id, name).subscribe({
          next: () => {
            dialog.close();
            this.refreshAllergens();
          },
          error: (error: HttpErrorResponse) => {
            this.editErrorMessage = this.getErrorMessage(
              error, 'Izmena alergena nije uspela.'
            );
            this.changeDetector.markForCheck();
          }
        });
      },
      error: () => {
        this.editErrorMessage = 'Učitavanje alergena nije uspelo.';
        this.changeDetector.markForCheck();
      }
    });
  }

  deleteAllergen(allergen: Allergen): void {
    const confirmed = window.confirm(
      `Da li ste sigurni da želite da obrišete alergen "${allergen.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.listErrorMessage = '';

    this.allergenService.delete(allergen.id).subscribe({
      next: () => this.refreshAllergens(),
      error: (error: HttpErrorResponse) => {
        this.listErrorMessage = this.getErrorMessage(
          error, 'Brisanje alergena nije uspelo.'
        );
        this.changeDetector.markForCheck();
      }
    });
  }

  resetEdit(): void {
    this.editingId = null;
    this.editingAllergenName = '';
    this.editErrorMessage = '';
  }

  private loadAllergens(): Observable<Allergen[]> {
    return this.allergenService.getAll().pipe(
      shareReplay({ bufferSize: 1, refCount: true })
    );
  }

  private refreshAllergens(): void {
    this.listErrorMessage = '';
    this.allergens$ = this.loadAllergens();
    this.changeDetector.markForCheck();
  }

  private getErrorMessage(error: HttpErrorResponse, fallback: string): string {
    const message = error.error?.error;
    return typeof message === 'string' ? message : fallback;
  }
}
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component } from '@angular/core';
import { catchError, EMPTY, map, startWith, Subject, switchMap } from 'rxjs';
import { AdminColumn } from '../admin-table/admin-table.component';
import { RecipeTypeService } from '../../../../../core/services/recipe-type.service';
import {
  RecipeType,
  RecipeTypeGroup,
} from '../../../../../shared/models/recipe-type.model';

interface RecipeTypeForm {
  name: string;
  editingId: RecipeType['id'] | null;
  error: string;
}

@Component({
  selector: 'app-recipe-management',
  standalone: false,
  styleUrl: './recipe-management.component.scss',
  templateUrl: './recipe-management.component.html',
})
export class RecipeManagement {
  readonly columns: AdminColumn<RecipeType>[] = [
  { label: 'Naziv', value: row => row.name },
  ];

activeGroup: RecipeTypeGroup = 'meal';
  private readonly groups: {
    key: RecipeTypeGroup;
    title: string;
    description: string;
  }[] = [
    {
      key: 'meal',
      title: 'Tipovi obroka',
      description: 'Klasifikacija prema vrsti obroka.',
    },
    {
      key: 'dish',
      title: 'Tipovi jela',
      description: 'Klasifikacija prema vrsti jela.',
    },
    {
      key: 'diet',
      title: 'Tipovi ishrane',
      description: 'Klasifikacija prema načinu ishrane.',
    },
  ];

  readonly forms: Record<RecipeTypeGroup, RecipeTypeForm> = {
    meal: { name: '', editingId: null, error: '' },
    dish: { name: '', editingId: null, error: '' },
    diet: { name: '', editingId: null, error: '' },
  };

  private readonly reloadTypes = new Subject<void>();

  readonly groups$;
  loadError = '';

  constructor(
    private readonly recipeTypeService: RecipeTypeService,
    private readonly changeDetector: ChangeDetectorRef,
  ) {
    this.groups$ = this.reloadTypes.pipe(
      startWith(undefined),
      switchMap(() => {
        this.loadError = '';

        return recipeTypeService.getAll().pipe(
          catchError(() => {
            this.loadError = 'Učitavanje tipova recepata nije uspelo.';
            this.changeDetector.markForCheck();
            return EMPTY;
          }),
        );
      }),
      map(types => this.groups.map(group => ({
        ...group,
        types: types.filter(type => type.group === group.key),
      }))),
    );
  }

  save(group: RecipeTypeGroup, types: RecipeType[]): void {
  const form = this.forms[group];
  const name = form.name.trim();
  form.error = '';

  const duplicate = types.some(type =>
    type.id !== form.editingId &&
    type.name.toLowerCase() === name.toLowerCase()
  );

  if (duplicate) {
    form.error = 'Tip sa ovim nazivom vec postoji.';
    return;
  }

  this.recipeTypeService.save(group, name, form.editingId).subscribe({
    next: () => {
      this.cancelEdit(group);
      this.reloadTypes.next();
    },
    error: (error: unknown) => {
      this.showError(group, error, 'Čuvanje tipa nije uspelo.');
    },
  });
}

  edit(type: RecipeType): void {
    this.forms[type.group] = {
      name: type.name,
      editingId: type.id,
      error: '',
    };
  }

  delete(type: RecipeType): void {
    if (!window.confirm(`Da li želite da obrišete tip „${type.name}“?`)) {
      return;
    }

    const { group, id } = type;
    this.forms[group].error = '';

    this.recipeTypeService.delete(type).subscribe({
      next: () => {
        if (this.forms[group].editingId === id) {
          this.cancelEdit(group);
        }

        this.reloadTypes.next();
      },
      error: (error: unknown) => {
        this.showError(group, error, 'Brisanje tipa nije uspelo.');
      },
    });
  }

  cancelEdit(group: RecipeTypeGroup): void {
    this.forms[group] = { name: '', editingId: null, error: '' };
  }

  private showError(group: RecipeTypeGroup, error: unknown, fallback: string): void {
    let message = fallback;

    if (error instanceof HttpErrorResponse && typeof error.error?.error === 'string') {
      message = error.error.error;
    } else if (error instanceof Error && !(error instanceof HttpErrorResponse)) {
      message = error.message;
    }

    this.forms[group].error = message;
    this.changeDetector.markForCheck();
  }
}
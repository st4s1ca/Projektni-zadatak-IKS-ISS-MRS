import { AdminColumn } from '../admin-table/admin-table.component';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component } from '@angular/core';
import { catchError, EMPTY, map, startWith, Subject, switchMap } from 'rxjs';

import { RecipeTypeService } from '../../../../../core/services/recipe-type.service';
import { RecipeType, RecipeTypeGroup } from '../../../../../shared/models/recipe-type.model';
import { englishUiError } from '../../../../../shared/models/utils/ui-messages';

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
    { label: 'Name', value: row => row.name },
  ];

  activeGroup: RecipeTypeGroup = 'meal';

  private readonly groups: {
    key: RecipeTypeGroup;
    title: string;
    description: string;
  }[] = [
    {
      key: 'meal',
      title: 'Meal types',
      description: 'Organize recipes by meal.',
    },
    {
      key: 'dish',
      title: 'Dish types',
      description: 'Organize recipes by dish type.',
    },
    {
      key: 'diet',
      title: 'Diet types',
      description: 'Organize recipes by dietary preference.',
    },
  ];

  readonly forms: Record<RecipeTypeGroup, RecipeTypeForm> = {
    meal: { name: '', editingId: null, error: '' },
    dish: { name: '', editingId: null, error: '' },
    diet: { name: '', editingId: null, error: '' },
  };

  editForm: RecipeTypeForm = {
    name: '',
    editingId: null,
    error: '',
  };

  private readonly reloadTypes = new Subject<void>();

  readonly groups$;

  loadError = '';
  saving = false;

  constructor(private readonly recipeTypeService: RecipeTypeService, private readonly changeDetector: ChangeDetectorRef) {
    this.groups$ = this.reloadTypes.pipe(
      startWith(undefined),
      switchMap(() => {
        this.loadError = '';

        return recipeTypeService.getAll().pipe(
          catchError(() => {
            this.loadError = 'Unable to load recipe types.';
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

  edit(type: RecipeType, dialog: HTMLDialogElement): void {
    this.editForm = {
      name: type.name,
      editingId: type.id,
      error: '',
    };

    dialog.showModal();
  }

  save(group: RecipeTypeGroup, types: RecipeType[], dialog?: HTMLDialogElement): void {
    if (this.saving) {
      return;
    }

    const form = dialog ? this.editForm : this.forms[group];

    if (dialog && form.editingId === null) {
      return;
    }

    const name = form.name.trim();
    form.error = '';

    if (!name) {
      form.error = 'Type name is required.';
      return;
    }

    const duplicate = types.some(type => type.id !== form.editingId && type.name.toLowerCase() === name.toLowerCase());

    if (duplicate) {
      form.error = 'A type with this name already exists.';
      return;
    }

    this.saving = true;

    this.recipeTypeService.save(group, name, form.editingId).subscribe({
      next: () => {
        this.saving = false;
        form.name = '';
        dialog?.close();
        this.reloadTypes.next();
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.saving = false;
        this.showError(form, error, 'Unable to save the type.');
      },
    });
  }

  delete(type: RecipeType): void {
    if (!window.confirm(`Do you want to delete the type „${type.name}“?`)) {
      return;
    }

    const form = this.forms[type.group];

    form.error = '';

    this.recipeTypeService.delete(type).subscribe({
      next: () => {
        this.reloadTypes.next();
      },
      error: (error: unknown) => {
        this.showError(form, error, 'Unable to delete the type.');
      },
    });
  }

  private showError(form: RecipeTypeForm, error: unknown, fallback: string): void {
    form.error = fallback;

    if (error instanceof HttpErrorResponse && typeof error.error?.error === 'string') {
      form.error = englishUiError(error.error.error, fallback);
    } else if (error instanceof Error && !(error instanceof HttpErrorResponse)) {
      form.error = englishUiError(error.message, fallback);
    }

    this.changeDetector.markForCheck();
  }
}
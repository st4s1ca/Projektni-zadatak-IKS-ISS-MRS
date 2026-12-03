import { Component } from '@angular/core';
import { map } from 'rxjs';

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

  readonly groups$;

  constructor(private readonly recipeTypeService: RecipeTypeService) {
    this.groups$ = recipeTypeService.getAll().pipe(
      map(types => this.groups.map(group => ({
        ...group,
        types: types.filter(type => type.group === group.key),
      })))
    );
  }

  save(group: RecipeTypeGroup): void {
    const form = this.forms[group];
    const error = this.recipeTypeService.save(group, form.name, form.editingId);

    if (error) {
      form.error = error;
      return;
    }

    this.cancelEdit(group);
  }

  edit(type: RecipeType): void {
    this.forms[type.group] = {
      name: type.name,
      editingId: type.id,
      error: '',
    };
  }

  delete(type: RecipeType): void {
    if (window.confirm(`Da li želite da obrišete tip „${type.name}“?`)) {
      this.recipeTypeService.delete(type);

      if (this.forms[type.group].editingId === type.id) {
        this.cancelEdit(type.group);
      }
    }
  }

  cancelEdit(group: RecipeTypeGroup): void {
    this.forms[group] = { name: '', editingId: null, error: '' };
  }
}
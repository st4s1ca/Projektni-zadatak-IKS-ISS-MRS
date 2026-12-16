
import { Component, signal } from '@angular/core';
import { NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import {
  RecipeService,
  KreiranjeReceptaRequest,
  ReceptResponse
} from '../../../../core/services/recipe.service';

@Component({
  selector: 'app-recipe-create',
  standalone: false,
  templateUrl: './recipe-create.component.html',
  styleUrl: './recipe-create.component.scss'
})
export class RecipeCreate {

  naziv = '';
  opis = '';
  brojPorcija: number | null = 1;
  trajanjePripremeMinuti: number | null = 0;
  regionAutora = '';

  isSaving = signal(false);
  errorMessage = signal('');
  successMessage = signal('');

  savedRecipe = signal<ReceptResponse | null>(null);

  constructor(
    private readonly recipeService: RecipeService
  ) {}

  onSubmit(form: NgForm): void {

    if (form.invalid || this.isSaving()) {
      return;
    }

    const naziv = this.naziv.trim();
    const opis = this.opis.trim();
    const regionAutora = this.regionAutora.trim();

    if (!naziv || naziv.length > 255) {
      this.errorMessage.set(
        'Recipe name is required and must not exceed 255 characters.'
      );
      return;
    }

    if (
      this.brojPorcija === null ||
      !Number.isInteger(this.brojPorcija) ||
      this.brojPorcija <= 0
    ) {
      this.errorMessage.set(
        'Number of servings must be a positive integer.'
      );
      return;
    }

    if (
      this.trajanjePripremeMinuti === null ||
      !Number.isInteger(this.trajanjePripremeMinuti) ||
      this.trajanjePripremeMinuti < 0
    ) {
      this.errorMessage.set(
        'Preparation time must be a non-negative integer.'
      );
      return;
    }

    if (regionAutora.length > 255) {
      this.errorMessage.set(
        'Region must not exceed 255 characters.'
      );
      return;
    }

    const request: KreiranjeReceptaRequest = {
      naziv,
      opis: opis || null,
      brojPorcija: this.brojPorcija,
      trajanjePripremeMinuti: this.trajanjePripremeMinuti,
      regionAutora: regionAutora || null
    };

    this.errorMessage.set('');
    this.successMessage.set('');
    this.savedRecipe.set(null);
    this.isSaving.set(true);

    this.recipeService.createRecipe(request).subscribe({
      next: (recipe) => {
        this.isSaving.set(false);
        this.savedRecipe.set(recipe);

        this.successMessage.set(
          'Recipe successfully created!'
        );

        form.resetForm({
          naziv: '',
          opis: '',
          brojPorcija: 1,
          trajanjePripremeMinuti: 0,
          regionAutora: ''
        });
      },

      error: (error: HttpErrorResponse) => {
        this.isSaving.set(false);

        if (error.status === 401) {
          this.errorMessage.set(
            'Your session has expired. Please sign in again.'
          );
        } else if (error.status === 403) {
          this.errorMessage.set(
            'You do not have permission to create recipes.'
          );
        } else if (error.status === 400) {
          this.errorMessage.set(
            error.error?.detail ||
            error.error?.message ||
            'Please check the entered recipe information.'
          );
        } else if (error.status === 0) {
          this.errorMessage.set(
            'Cannot connect to the server.'
          );
        } else {
          this.errorMessage.set(
            'Could not create recipe. Please try again.'
          );
        }
      }
    });
  }
}

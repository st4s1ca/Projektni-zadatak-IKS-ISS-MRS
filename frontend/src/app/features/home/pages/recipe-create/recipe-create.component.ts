
import { Component, OnInit, signal, ViewChild } from '@angular/core';
import { NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import {
  RecipeService,
  KreiranjeReceptaRequest,
  ReceptResponse
} from '../../../../core/services/recipe.service';

import { RecipeTypeService } from '../../../../core/services/recipe-type.service';
import { RecipeType } from '../../../../shared/models/recipe-type.model';
import { RecipeIngredientRequest } from '../../../../shared/models/ingredient.model';
import { RecipeIngredientsComponent } from '../../components/recipe-ingredients/recipe-ingredients.component';

@Component({
  selector: 'app-recipe-create',
  standalone: false,
  templateUrl: './recipe-create.component.html',
  styleUrl: './recipe-create.component.scss'
})
export class RecipeCreate implements OnInit {
  @ViewChild(RecipeIngredientsComponent) private ingredientEditor!: RecipeIngredientsComponent;
  sastojci: RecipeIngredientRequest[] | null = [];

  naziv = '';
  opis = '';
  brojPorcija: number | null = 1;
  trajanjePripremeMinuti: number | null = 0;
  regionAutora = '';

  tipJelaId: RecipeType['id'] | null = null;
  tipObrokaId: RecipeType['id'] | null = null;
  tipIshraneId: RecipeType['id'] | null = null;

  tipoviJela: RecipeType[] = [];
  tipoviObroka: RecipeType[] = [];
  tipoviIshrane: RecipeType[] = [];

  isLoadingTypes = signal(false);
  typesError = signal('');

  isSaving = signal(false);
  errorMessage = signal('');
  successMessage = signal('');

  savedRecipe = signal<ReceptResponse | null>(null);

  constructor(
    private readonly recipeService: RecipeService,
    private readonly recipeTypeService: RecipeTypeService
  ) {}

  ngOnInit(): void {
    this.loadRecipeTypes();
  }

  loadRecipeTypes(): void {
    this.isLoadingTypes.set(true);
    this.typesError.set('');

    this.recipeTypeService.getAll().subscribe({
      next: (types) => {
        this.tipoviJela = types.filter(
          type => type.group === 'dish'
        );

        this.tipoviObroka = types.filter(
          type => type.group === 'meal'
        );

        this.tipoviIshrane = types.filter(
          type => type.group === 'diet'
        );

        this.isLoadingTypes.set(false);

        if (
          this.tipoviJela.length === 0 ||
          this.tipoviObroka.length === 0 ||
          this.tipoviIshrane.length === 0
        ) {
          this.typesError.set(
            'Some recipe types are not available.'
          );
        }
      },

      error: (error: HttpErrorResponse) => {
        this.isLoadingTypes.set(false);

        if (error.status === 401) {
          this.typesError.set(
            'Please sign in again to load recipe types.'
          );
        } else if (error.status === 403) {
          this.typesError.set(
            'You do not have permission to load recipe types.'
          );
        } else if (error.status === 0) {
          this.typesError.set(
            'Cannot connect to the server.'
          );
        } else {
          this.typesError.set(
            'Could not load recipe types.'
          );
        }
      }
    });
  }

  onSubmit(form: NgForm): void {

    if (
      form.invalid ||
      this.sastojci === null ||
      this.isSaving() ||
      this.isLoadingTypes() ||
      !!this.typesError()
    ) {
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

    const validDish = this.tipoviJela.some(
      type => type.id === this.tipJelaId
    );

    const validMeal = this.tipoviObroka.some(
      type => type.id === this.tipObrokaId
    );

    const validDiet = this.tipoviIshrane.some(
      type => type.id === this.tipIshraneId
    );

    if (!validDish || !validMeal || !validDiet) {
      this.errorMessage.set(
        'Please select a dish type, meal type and diet type.'
      );
      return;
    }

    const tipJelaId = Number(this.tipJelaId);
    const tipObrokaId = Number(this.tipObrokaId);
    const tipIshraneId = Number(this.tipIshraneId);

    if (
      !Number.isSafeInteger(tipJelaId) ||
      tipJelaId <= 0 ||
      !Number.isSafeInteger(tipObrokaId) ||
      tipObrokaId <= 0 ||
      !Number.isSafeInteger(tipIshraneId) ||
      tipIshraneId <= 0
    ) {
      this.errorMessage.set(
        'Invalid recipe type selection.'
      );
      return;
    }

    const request: KreiranjeReceptaRequest = {
      naziv,
      opis: opis || null,
      brojPorcija: this.brojPorcija,
      trajanjePripremeMinuti: this.trajanjePripremeMinuti,
      regionAutora: regionAutora || null,
      tipJelaId,
      tipObrokaId,
      tipIshraneId,
      sastojci: this.sastojci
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
          regionAutora: '',
          tipJelaId: null,
          tipObrokaId: null,
          tipIshraneId: null
        });

        this.tipJelaId = null;
        this.tipObrokaId = null;
        this.tipIshraneId = null;
        this.ingredientEditor.reset();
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
            typeof error.error?.detail === 'string'
              ? error.error.detail
              : typeof error.error?.message === 'string'
                ? error.error.message
                : 'Please check the entered recipe information.'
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

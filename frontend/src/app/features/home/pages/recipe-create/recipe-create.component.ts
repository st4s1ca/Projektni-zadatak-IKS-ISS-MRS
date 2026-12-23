
import { Component, OnInit, signal, ViewChild } from '@angular/core';
import { NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, EMPTY, switchMap } from 'rxjs';
import { AuthService } from '../../../../core/services/auth.service';

import {
  RecipeService,
  KreiranjeReceptaRequest,
  ReceptDetaljiResponse,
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
  readonly editing: boolean;
  readonly original = signal<ReceptDetaljiResponse | null>(null);
  changes: { name: string; before?: string; after?: string }[] = [];

  constructor(
    route: ActivatedRoute,
    private readonly router: Router,
    private readonly authService: AuthService,
    private readonly recipeService: RecipeService,
    private readonly recipeTypeService: RecipeTypeService
  ) {
    this.editing = route.snapshot.paramMap.has('id');
    if (!this.editing) return;

    route.paramMap.pipe(
      switchMap(params => {
        const id = Number(params.get('id'));
        this.original.set(null);
        this.errorMessage.set('');
        if (!Number.isSafeInteger(id) || id <= 0) {
          this.errorMessage.set('Invalid recipe ID.');
          return EMPTY;
        }
        return this.recipeService.getById(id).pipe(
          catchError((error: HttpErrorResponse) => {
            this.errorMessage.set(error.status === 404
              ? 'Recipe not found.' : 'Could not load the recipe. Please try again.');
            return EMPTY;
          })
        );
      }),
      takeUntilDestroyed()
    ).subscribe(recipe => {
      if (recipe.autorId !== this.authService.currentUser()?.korisnikId) {
        this.errorMessage.set('Only the author can edit this recipe.');
        return;
      }
      this.naziv = recipe.naziv;
      this.opis = recipe.opis ?? '';
      this.brojPorcija = recipe.brojPorcija;
      this.trajanjePripremeMinuti = recipe.trajanjePripremeMinuti;
      this.regionAutora = recipe.regionAutora ?? '';
      this.tipJelaId = recipe.tipJelaId ?? null;
      this.tipObrokaId = recipe.tipObrokaId ?? null;
      this.tipIshraneId = recipe.tipIshraneId ?? null;
      this.sastojci = recipe.sastojci.length ? null : [];
      this.original.set(recipe);
    });
  }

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

  private reviewChanges(original: ReceptDetaljiResponse, request: KreiranjeReceptaRequest): void {
    const typeName = (types: RecipeType[], id?: number | null) =>
      types.find(type => type.id === id)?.name ?? (id == null ? undefined : String(id));

    const fields = [
      { name: 'Recipe name', before: original.naziv, after: request.naziv },
      { name: 'Description', before: original.opis || undefined, after: request.opis || undefined },
      { name: 'Dish type', before: typeName(this.tipoviJela, original.tipJelaId),
        after: typeName(this.tipoviJela, request.tipJelaId) },
      { name: 'Meal type', before: typeName(this.tipoviObroka, original.tipObrokaId),
        after: typeName(this.tipoviObroka, request.tipObrokaId) },
      { name: 'Diet type', before: typeName(this.tipoviIshrane, original.tipIshraneId),
        after: typeName(this.tipoviIshrane, request.tipIshraneId) },
      { name: 'Number of servings', before: String(original.brojPorcija), after: String(request.brojPorcija) },
      { name: 'Preparation time', before: original.trajanjePripremeMinuti + ' min',
        after: request.trajanjePripremeMinuti + ' min' },
      { name: 'Region', before: original.regionAutora || undefined, after: request.regionAutora || undefined }
    ];
    this.changes = [
      ...fields.filter(field => field.before !== field.after),
      ...this.ingredientEditor.changes()
    ];
  }

  onSubmit(form: NgForm, confirmation?: HTMLDialogElement): void {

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

    const original = this.original();
    if (this.editing && !original) return;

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

    if (original && confirmation) {
      this.reviewChanges(original, request);
      confirmation.showModal();
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');
    this.savedRecipe.set(null);
    this.isSaving.set(true);

    const save = original
      ? this.recipeService.updateRecipe(original.id, request)
      : this.recipeService.createRecipe(request);

    save.subscribe({
      next: (recipe) => {
        this.isSaving.set(false);
        if (original) {
          void this.router.navigate(['/profile'], { state: { recipeUpdated: true } });
          return;
        }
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
            this.editing ? 'Only the author can edit this recipe.' : 'You do not have permission to create recipes.'
          );
        } else if (this.editing && error.status === 404) {
          this.errorMessage.set('This recipe no longer exists.');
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
            this.editing ? 'Could not update recipe. Please try again.' : 'Could not create recipe. Please try again.'
          );
        }
      }
    });
  }
}

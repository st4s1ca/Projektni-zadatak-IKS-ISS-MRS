
import { Component, OnDestroy, OnInit, signal, ViewChild } from '@angular/core';
import { NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, EMPTY, switchMap } from 'rxjs';
import { AuthService } from '../../../../core/services/auth.service';

import {
  RecipeService,
  KreiranjeReceptaRequest,
  ReceptDetaljiResponse
} from '../../../../core/services/recipe.service';

import { RecipeTypeService } from '../../../../core/services/recipe-type.service';
import { RecipeType } from '../../../../shared/models/recipe-type.model';
import { RecipeIngredientRequest } from '../../../../shared/models/ingredient.model';
import { RecipeIngredientsComponent } from '../../components/recipe-ingredients/recipe-ingredients.component';

type MediaTarget = 'main' | 'gallery' | 'video';
interface MediaPreview {
  url: string;
  file?: File;
}

@Component({
  selector: 'app-recipe-create',
  standalone: false,
  templateUrl: './recipe-create.component.html',
  styleUrl: './recipe-create.component.scss'
})
export class RecipeCreate implements OnInit, OnDestroy {
  @ViewChild(RecipeIngredientsComponent) private ingredientEditor!: RecipeIngredientsComponent;
  sastojci: RecipeIngredientRequest[] | null = [];

  naziv = '';
  opis = '';
  brojPorcija: number | null = 1;
  trajanjePripremeMinuti: number | null = 0;
  regionAutora = '';
  drzava = '';
  regionPorekla = '';
  grad = '';
  sirina: number | null = null;
  duzina: number | null = null;
  prica = '';
  mainPhoto: MediaPreview | null = null;
  gallery: MediaPreview[] = [];
  video: MediaPreview | null = null;
  videoLink = '';
  mediaError = '';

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
      this.drzava = recipe.drzava ?? '';
      this.regionPorekla = recipe.regionPorekla ?? '';
      this.grad = recipe.grad ?? '';
      this.sirina = recipe.sirina;
      this.duzina = recipe.duzina;
      this.prica = recipe.prica ?? '';
      this.clearMedia();
      this.mainPhoto = recipe.imageUrl ? { url: recipe.imageUrl } : null;
      this.gallery = recipe.fotografije.map(url => ({ url }));
      this.video = recipe.videoUrl ? { url: recipe.videoUrl } : null;
      this.videoLink = recipe.videoLink ?? '';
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

  ngOnDestroy(): void {
    this.clearMedia();
  }

  private release(item: MediaPreview | null): void {
    if (item?.file) URL.revokeObjectURL(item.url);
  }

  private clearMedia(): void {
    this.release(this.mainPhoto);
    this.release(this.video);
    this.gallery.forEach(photo => this.release(photo));
    this.mainPhoto = this.video = null;
    this.gallery = [];
    this.videoLink = '';
    this.mediaError = '';
  }

  removeMedia(target: MediaTarget, index = 0): void {
    if (this.isSaving()) return;
    this.mediaError = '';
    if (target === 'main') {
      this.release(this.mainPhoto);
      this.mainPhoto = null;
    } else if (target === 'video') {
      this.release(this.video);
      this.video = null;
      this.videoLink = '';
    } else {
      this.release(this.gallery[index]);
      this.gallery.splice(index, 1);
    }
  }

  dropMedia(event: DragEvent, target: MediaTarget, index?: number): void {
    event.preventDefault();
    if (event.dataTransfer) this.addMedia(event.dataTransfer.files, target, index);
  }

  addMedia(files: FileList | null, target: MediaTarget, index?: number): void {
    if (this.isSaving() || !files?.length) return;
    if ((target !== 'gallery' || index !== undefined) && files.length !== 1) {
      this.mediaError = 'Choose one file to replace this item.';
      return;
    }
    const video = target === 'video';
    const types = video ? ['video/mp4'] : ['image/jpeg', 'image/png'];
    const selected = Array.from(files);
    if (selected.some(file => !types.includes(file.type) || !file.size ||
        file.size > (video ? 50 : 3) * 1024 * 1024)) {
      this.mediaError = video ? 'Choose an MP4 video up to 50 MB.' : 'Choose JPG or PNG photos up to 3 MB each.';
      return;
    }

    this.mediaError = '';
    const items = selected.map(file => ({ file, url: URL.createObjectURL(file) }));
    if (target === 'gallery') {
      if (index === undefined) this.gallery.push(...items);
      else {
        this.release(this.gallery[index]);
        this.gallery[index] = items[0];
      }
    } else {
      this.removeMedia(target);
      if (video) this.video = items[0];
      else this.mainPhoto = items[0];
    }
  }

  get invalidMedia(): boolean {
    return !!this.mediaError || (!!this.videoLink.trim() && !this.validVideoLink);
  }

  get validVideoLink(): string | null {
    const link = this.videoLink.trim();
    if (!/^https?:\/\//i.test(link) || /[\s\\]/.test(link)) return null;
    try {
      const url = new URL(link);
      return url.username || url.password ? null : link;
    } catch {
      return null;
    }
  }

  get invalidOrigin(): boolean {
    const hasPlace = !!(this.drzava.trim() || this.regionPorekla.trim() || this.grad.trim());
    if (!hasPlace && this.sirina == null && this.duzina == null) return false;
    return !hasPlace || this.sirina == null || this.duzina == null ||
      Math.abs(this.sirina) > 90 || Math.abs(this.duzina) > 180;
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

    const extras = request.dodaci!;
    const fields = [
      { name: 'Country', before: original.drzava ?? undefined, after: extras.drzava ?? undefined },
      { name: 'Region of origin', before: original.regionPorekla ?? undefined, after: extras.regionPorekla ?? undefined },
      { name: 'City', before: original.grad ?? undefined, after: extras.grad ?? undefined },
      { name: 'Latitude', before: original.sirina?.toString(), after: extras.sirina?.toString() },
      { name: 'Longitude', before: original.duzina?.toString(), after: extras.duzina?.toString() },
      { name: 'Story', before: original.prica ?? undefined, after: extras.prica ?? undefined },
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
    const media: typeof this.changes = [];
    if (this.mainPhoto?.file || extras.ukloniGlavnu) {
      media.push({ name: 'Main photo', before: original.imageUrl ? 'Current photo' : undefined,
        after: this.mainPhoto?.file?.name });
    }
    original.fotografije.forEach((url, i) => {
      if (!extras.fotografije.includes(url)) media.push({ name: 'Gallery', before: 'Photo ' + (i + 1) });
    });
    this.gallery.forEach((photo, i) => {
      if (photo.file) media.push({ name: 'Gallery photo ' + (i + 1), after: photo.file.name });
    });
    if (this.video?.file || extras.ukloniVideo || original.videoLink !== extras.videoLink) {
      media.push({ name: 'Video', before: original.videoUrl ? 'Current video' : original.videoLink ?? undefined,
        after: this.video?.file?.name ?? extras.videoLink ?? undefined });
    }
    this.changes = [
      ...fields.filter(field => field.before !== field.after),
      ...media,
      ...this.ingredientEditor.changes()
    ];
  }

  onSubmit(form: NgForm, confirmation?: HTMLDialogElement): void {

    if (
      form.invalid ||
      this.invalidOrigin || this.invalidMedia ||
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
      sastojci: this.sastojci,
      dodaci: {
        drzava: this.drzava.trim() || null,
        regionPorekla: this.regionPorekla.trim() || null,
        grad: this.grad.trim() || null,
        sirina: this.sirina,
        duzina: this.duzina,
        prica: this.prica.trim() || null,
        ukloniGlavnu: !!original?.imageUrl && !this.mainPhoto,
        fotografije: this.gallery.map(photo => photo.file ? null : photo.url),
        ukloniVideo: !!(original?.videoUrl || original?.videoLink) && !this.video && !this.validVideoLink,
        videoLink: this.validVideoLink
      }
    };

    if (original && confirmation) {
      this.reviewChanges(original, request);
      confirmation.showModal();
      return;
    }

    this.errorMessage.set('');
    this.isSaving.set(true);

    const files = {
      glavna: this.mainPhoto?.file,
      fotografije: this.gallery.flatMap(photo => photo.file ? [photo.file] : []),
      video: this.video?.file
    };
    const save = original
      ? this.recipeService.updateRecipe(original.id, request, files)
      : this.recipeService.createRecipe(request, files);

    save.subscribe({
      next: (recipe) => {
        this.isSaving.set(false);
        if (original) {
          void this.router.navigate(['/profile'], { state: { recipeUpdated: true } });
          return;
        }
        void this.router.navigate(['/recipes', recipe.id], {
          info: 'recipeCreated',
          replaceUrl: true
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
            this.editing ? 'Only the author can edit this recipe.' : 'You do not have permission to create recipes.'
          );
        } else if (this.editing && error.status === 404) {
          this.errorMessage.set('This recipe no longer exists.');
        } else if (error.status === 413) {
          this.errorMessage.set('Choose files under 80 MB in total, with videos up to 50 MB.');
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

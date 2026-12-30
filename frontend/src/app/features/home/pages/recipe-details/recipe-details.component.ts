import { englishUiError } from '../../../../shared/models/utils/ui-messages';
import { ViewportScroller } from '@angular/common';
import {
  ChangeDetectorRef,
  Component,
  DestroyRef,
  OnInit,
  signal
} from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../../../core/services/auth.service';
import { RecipeCommentService } from '../../../../core/services/recipe-comment.service';
import { CommentSort, RecipeComment } from '../../../../shared/models/recipe-comment.model';
import {
  RecipeService,
  ReceptDetaljiResponse,
  OcenaRezimeResponse
} from '../../../../core/services/recipe.service';
import { RecipeIngredientRequest, unitLabels } from '../../../../shared/models/ingredient.model';

@Component({
  selector: 'app-recipe-details',
  standalone: false,
  templateUrl: './recipe-details.component.html',
  styleUrl: './recipe-details.component.scss'
})
export class RecipeDetails implements OnInit {
  recipe: ReceptDetaljiResponse | null = null;
  readonly showCreatedMessage = signal(false);
  readonly units = unitLabels;
  editingIngredients = false;
  draftIngredients: RecipeIngredientRequest[] | null = null;
  readonly savingIngredients = signal(false);
  ingredientError = '';
  ingredientSuccess = '';
  isLoading = true;
  errorMessage = '';
  ratingSummary: OcenaRezimeResponse | null = null;
  ratingLoading = false;
  ratingSaving = false;
  ratingError = '';
  readonly stars = [1, 2, 3, 4, 5];
  comments: RecipeComment[] = [];
  commentSort: CommentSort = 'newest';
  commentLoading = false;
  commentSaving = false;
  commentError = '';
  newCommentText = '';
  newCommentFiles: File[] = [];

  constructor(
    private readonly route: ActivatedRoute,
    private readonly recipeService: RecipeService,
    private readonly commentService: RecipeCommentService,
    public readonly authService: AuthService,
    private readonly cdr: ChangeDetectorRef,
    router: Router,
    viewport: ViewportScroller,
    destroyRef: DestroyRef
  ) {
    if (router.currentNavigation()?.extras.info === 'recipeCreated') {
      viewport.scrollToPosition([0, 0]);
      this.showCreatedMessage.set(true);
      const timeout = setTimeout(() => this.showCreatedMessage.set(false), 3000);
      destroyRef.onDestroy(() => clearTimeout(timeout));
    }
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (!Number.isSafeInteger(id) || id <= 0) {
      this.errorMessage = 'Invalid recipe ID.';
      this.isLoading = false;
      return;
    }

    this.recipeService.getById(id).subscribe({
      next: (recipe) => {
        this.recipe = recipe;
        this.isLoading = false;
        this.loadRatings(id);
        this.loadComments();
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Error loading recipe:', error);

        this.errorMessage = error.status === 404
          ? 'Recipe not found.'
          : 'Failed to load recipe.';

        this.isLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  get isAuthor(): boolean {
    return this.authService.isAuthenticated() &&
      this.authService.currentUser()?.korisnikId === this.recipe?.autorId;
  }

  editIngredients(): void {
    if (!this.recipe || !this.isAuthor) return;
    this.ingredientSuccess = '';
    this.ingredientError = '';
    // Sačekaj da editor poveže sve sačuvane sastojke sa katalogom.
    this.draftIngredients = this.recipe.sastojci.length ? null : [];
    this.editingIngredients = true;
  }

  cancelIngredients(): void {
    this.editingIngredients = false;
    this.draftIngredients = null;
    this.ingredientError = '';
  }

  saveIngredients(): void {
    const recipe = this.recipe;
    if (!recipe || !this.isAuthor || this.savingIngredients() || this.draftIngredients === null) return;

    this.savingIngredients.set(true);
    this.ingredientError = '';
    this.recipeService.updateRecipe(recipe.id, {
      naziv: recipe.naziv,
      opis: recipe.opis,
      brojPorcija: recipe.brojPorcija,
      trajanjePripremeMinuti: recipe.trajanjePripremeMinuti,
      regionAutora: recipe.regionAutora,
      sastojci: this.draftIngredients
    }).subscribe({
      next: updated => {
        this.recipe = updated;
        this.cancelIngredients();
        this.ingredientSuccess = 'Ingredients updated successfully.';
        this.savingIngredients.set(false);
      },
      error: error => {
        this.ingredientError = englishUiError(error.error?.message,
          error.status === 401 || error.status === 403
            ? 'Please sign in as the author to update ingredients.'
            : 'Could not save ingredients. Please try again.');
        this.savingIngredients.set(false);
      }
    });
  }

  loadRatings(recipeId: number): void {
    this.ratingLoading = true;
    this.ratingError = '';
    this.recipeService.getRatingSummary(recipeId).subscribe({
      next: summary => {
        this.ratingSummary = summary;
        this.ratingLoading = false;
        this.cdr.markForCheck();
      },
      error: err => {
        console.error('Error loading ratings:', err);
        this.ratingError = 'Failed to load ratings.';
        this.ratingLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  rate(stars: number): void {
    if (!this.recipe || !this.authService.isAuthenticated() || this.ratingSaving) {
      return;
    }

    this.ratingSaving = true;
    this.ratingError = '';
    this.recipeService.rateRecipe(this.recipe.id, stars).subscribe({
      next: summary => {
        // API odmah vraca azuriran prosek, broj i licnu ocenu.
        this.ratingSummary = summary;
        this.ratingSaving = false;
        this.cdr.markForCheck();
      },
      error: err => {
        console.error('Error saving rating:', err);
        this.ratingError = err.status === 401 || err.status === 403
          ? 'Session expired. Please log in again.'
          : 'Could not save your rating. Please try again.';
        this.ratingSaving = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadComments(): void {
    if (!this.recipe) return;
    this.commentLoading = true;
    this.commentError = '';
    this.commentService.getComments(this.recipe.id, this.commentSort).subscribe({
      next: data => {
        this.comments = data;
        this.commentLoading = false;
        this.cdr.markForCheck();
      },
      error: err => {
        console.error('Error loading comments:', err);
        this.commentLoading = false;
        this.commentError = 'Unable to load comments.';
        this.cdr.markForCheck();
      }
    });
  }

  selectNewCommentFiles(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.addNewFiles(Array.from(input.files ?? []));
    input.value = '';
  }

  allowCommentDrop(event: DragEvent): void {
    event.preventDefault();
  }

  dropNewCommentFiles(event: DragEvent): void {
    event.preventDefault();
    this.addNewFiles(Array.from(event.dataTransfer?.files ?? []));
  }

  private addNewFiles(files: File[]): void {
    if (files.some(f => !['image/jpeg', 'image/png'].includes(f.type) || f.size > 3 * 1024 * 1024)) {
      this.commentError = 'Only JPG/PNG photos up to 3 MB are allowed.';
      return;
    }
    if (files.length + this.newCommentFiles.length > 5) {
      this.commentError = 'Maximum five photos per comment.';
      return;
    }
    this.newCommentFiles = [...this.newCommentFiles, ...files];
    this.commentError = '';
    this.cdr.markForCheck();
  }

  removeNewFile(index: number): void {
    this.newCommentFiles = this.newCommentFiles.filter((_, i) => i !== index);
  }

  postComment(): void {
    if (!this.recipe || !this.authService.isAuthenticated() ||
        this.commentSaving || !this.newCommentText.trim()) return;
    this.commentSaving = true;
    this.commentError = '';
    this.commentService.addComment(this.recipe.id, this.newCommentText, this.newCommentFiles)
      .subscribe({
        next: () => {
          this.commentSaving = false;
          this.newCommentText = '';
          this.newCommentFiles = [];
          this.loadComments();
          this.cdr.markForCheck();
        },
        error: err => {
          console.error('Error posting comment:', err);
          this.commentSaving = false;
          this.commentError = err.status === 401 || err.status === 403
            ? 'Log in again to post comments.'
            : 'Could not post your comment.';
          this.cdr.markForCheck();
        }
      });
  }
}

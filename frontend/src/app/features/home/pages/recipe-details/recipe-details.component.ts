import {
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../../../core/services/auth.service';
import {
  RecipeService,
  ReceptResponse,
  OcenaRezimeResponse
} from '../../../../core/services/recipe.service';

@Component({
  selector: 'app-recipe-details',
  standalone: false,
  templateUrl: './recipe-details.component.html',
  styleUrl: './recipe-details.component.scss'
})
export class RecipeDetails implements OnInit {
  recipe: ReceptResponse | null = null;
  isLoading = true;
  errorMessage = '';
  ratingSummary: OcenaRezimeResponse | null = null;
  ratingLoading = false;
  ratingSaving = false;
  ratingError = '';
  readonly stars = [1, 2, 3, 4, 5];

  constructor(
    private readonly route: ActivatedRoute,
    private readonly recipeService: RecipeService,
    public readonly authService: AuthService,
    private readonly cdr: ChangeDetectorRef
  ) {}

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
}

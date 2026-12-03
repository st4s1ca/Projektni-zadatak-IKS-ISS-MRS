import {
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import {
  RecipeService,
  ReceptResponse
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

  constructor(
    private readonly route: ActivatedRoute,
    private readonly recipeService: RecipeService,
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
}
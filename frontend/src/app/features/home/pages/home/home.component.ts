import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Recipe } from '../../../../shared/models/recipe.model';
import { RecipeService } from '../../../../core/services/recipe.service';

@Component({
  selector: 'app-home',
  standalone: false,
  styleUrl: './home.component.scss',
  templateUrl: './home.component.html',
})
export class Home implements OnInit {
  popularRecipes: Recipe[] = [];
  searchQuery = '';
  isLoading = true;
  errorMessage = '';

  constructor(
    private readonly recipeService: RecipeService,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.recipeService.getAll().subscribe({
      next: (recipes) => {
        this.popularRecipes = recipes.map(recipe => ({
          id: recipe.id,
          name: recipe.naziv,
          imageUrl: recipe.imageUrl ?? '',
          preparationTime: recipe.trajanjePripremeMinuti,
          rating: 0
        })).sort((a,b)=> b.rating - a.rating);
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: (err) => {
        console.error('Error loading recipes:', err);
        this.errorMessage = 'Failed to load recipes.';
        this.isLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  onSearch(event: Event, value: string): void {
    event.preventDefault();
    this.searchQuery = value.trim().toLowerCase();
  }
  
  get filteredRecipes(): Recipe[] {
    return this.popularRecipes.filter(recipe =>
      recipe.name.toLowerCase().includes(this.searchQuery)
    );
  }
}

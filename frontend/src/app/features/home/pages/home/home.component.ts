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
  currentPage = 0;
  totalPages = 0;

  isLoading = true;
  errorMessage = '';

  constructor(
    private readonly recipeService: RecipeService,
    private readonly cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadRecipes();
  }

  loadRecipes(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.markForCheck();

    this.recipeService.searchRecipes(
      this.searchQuery,
      this.currentPage
    ).subscribe({
      next: (response) => {

        this.popularRecipes = response.content
        .map(recipe => ({
          id: recipe.id,
          name: recipe.naziv,
          imageUrl: recipe.imageUrl ?? '',
          preparationTime: recipe.trajanjePripremeMinuti,
          rating: recipe.prosecnaOcena ?? 0,
          ratingCount: recipe.brojOcena ?? 0,
          author: recipe.korisnickoImeAutora ?? 'Unknown author'
        }))
        .sort((a, b) => b.rating - a.rating);

        this.currentPage = response.number;
        this.totalPages = response.totalPages;

        this.isLoading = false;
        this.cdr.markForCheck();
      },

      error: (err) => {
        console.error('Error loading recipes:', err);

        this.errorMessage = 'Failed to load recipes.';
        this.popularRecipes = [];
        this.isLoading = false;

        this.cdr.markForCheck();
      }
    });
  }

  onSearch(event: Event, value: string): void {
    event.preventDefault();

    this.searchQuery = value.trim();
    this.currentPage = 0;

    this.loadRecipes();
  }

  onSearchInput(value: string): void {
    if (value === '' && this.searchQuery !== '') {
      this.searchQuery = '';
      this.currentPage = 0;
      this.loadRecipes();
    }
  }

  goToPage(page: number): void {

    if (page < 0 || page >= this.totalPages) {
      return;
    }

    this.currentPage = page;
    this.loadRecipes();
  }
}
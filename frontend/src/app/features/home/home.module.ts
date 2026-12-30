import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { HomeRoutingModule } from './home-routing.module';
import { Home } from './pages/home/home.component';
import { RecipeCard } from './components/recipe-card/recipe-card.component';
import { RecipeCommentComponent } from './components/recipe-comment/recipe-comment.component';
import { ReportContentComponent } from './components/report-content/report-content.component';
import { AdminHome } from './pages/admin/admin-home/admin-home.component';
import { RecipeManagement } from './pages/admin/recipe-management/recipe-management.component';
import { IngredientCategories } from './pages/admin/ingredient-categories/ingredient-categories.component';
import { Allergens } from './pages/admin/allergens/allergens.component';
import { CategorySuggestions } from './pages/admin/category-suggestions/category-suggestions.component';
import { ContentReports } from './pages/admin/content-reports/content-reports.component';
import { RecipeDetails } from './pages/recipe-details/recipe-details.component';
import { RecipeCreate } from './pages/recipe-create/recipe-create.component';
import { Notifications } from './pages/notifications/notifications.component';
import { RecipeIngredientsComponent } from './components/recipe-ingredients/recipe-ingredients.component';
import { MyReports } from './pages/my-reports/my-reports.component';
import { AdminTableComponent, AdminRowDirective } from './pages/admin/admin-table/admin-table.component';

@NgModule({
  declarations: [
    Home,
    RecipeCard,
    RecipeCommentComponent,
    ReportContentComponent,
    AdminHome,
    RecipeManagement,
    IngredientCategories,
    Notifications,
    Allergens,
    CategorySuggestions,
    ContentReports,
    RecipeDetails,
    RecipeCreate,
    RecipeIngredientsComponent,
    MyReports,
  ],
  imports: [CommonModule, FormsModule, HomeRoutingModule, AdminTableComponent, AdminRowDirective],
})
export class HomeModule {}

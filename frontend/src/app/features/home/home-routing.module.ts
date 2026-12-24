
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { Home } from './pages/home/home.component';
import { AdminHome } from './pages/admin/admin-home/admin-home.component';
import { RecipeManagement } from './pages/admin/recipe-management/recipe-management.component';
import { IngredientCategories } from './pages/admin/ingredient-categories/ingredient-categories.component';
import { Allergens } from './pages/admin/allergens/allergens.component';
import { CategorySuggestions } from './pages/admin/category-suggestions/category-suggestions.component';
import { ContentReports } from './pages/admin/content-reports/content-reports.component';
import { RecipeDetails } from './pages/recipe-details/recipe-details.component';
import { RecipeCreate } from './pages/recipe-create/recipe-create.component';
import { Notifications } from './pages/notifications/notifications.component';
import { MyReports } from './pages/my-reports/my-reports.component';

import { adminGuard } from '../../core/guards/admin.guard';
import { authGuard } from '../../core/guards/auth.guard';

const routes: Routes = [
  {
    path: '',
    component: Home
  },
  {
    path: 'reports/my',
    component: MyReports,
    canActivate: [authGuard]
  },
  {
    path: 'recipes/new',
    component: RecipeCreate,
    canActivate: [authGuard]
  },
  {
    path: 'recipes/:id/edit',
    component: RecipeCreate,
    canActivate: [authGuard]
  },
  {
    path: 'recipes/:id',
    component: RecipeDetails
  },
  {
    path: 'admin',
    component: AdminHome,
    canActivate: [adminGuard]
  },
  {
    path: 'admin/recipe-management',
    component: RecipeManagement,
    canActivate: [adminGuard]
  },
  {
    path: 'admin/ingredient-categories',
    component: IngredientCategories,
    canActivate: [adminGuard]
  },
  {
    path: 'admin/allergens',
    component: Allergens,
    canActivate: [adminGuard]
  },
  {
    path: 'admin/category-suggestions',
    component: CategorySuggestions,
    canActivate: [adminGuard]
  },
  {
    path: 'notifications',
    component: Notifications,
    canActivate: [authGuard]
  },
  {
    path: 'admin/content-reports',
    component: ContentReports,
    canActivate: [adminGuard]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class HomeRoutingModule {}

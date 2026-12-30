
import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-home',
  standalone: false,
  styleUrl: './admin-home.component.scss',
  templateUrl: './admin-home.component.html',
})
export class AdminHome {

  constructor(private router: Router) {}

  adminSections = [
    {
      title: 'Recipe types',
      description: 'Manage recipe types and categories',
      icon: '🍰',
      route: '/admin/recipe-management'
    },
    {
      title: 'Ingredient categories',
      description: 'Manage ingredient categories',
      icon: '🥕',
      route: '/admin/ingredient-categories'
    },
    {
      title: 'Allergens',
      description: 'Manage food allergens',
      icon: '⚠️',
      route: '/admin/allergens'
    },
    {
      title: 'Category suggestions',
      description: 'Review suggestions for new ingredient categories',
      icon: '💡',
      route: '/admin/category-suggestions'
    },
    {
      title: 'Content reports',
      description: 'Review and moderate reported content',
      icon: '📋',
      route: '/admin/content-reports'
    }
  ];

  navigateTo(route: string): void {
    this.router.navigate([route]);
  }
}

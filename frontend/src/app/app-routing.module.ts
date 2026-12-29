
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { Profile } from './profile/profile.component';
import { Pantry } from './profile/pantry/pantry.component';
import { Login } from './auth/login/login.component';
import { authGuard } from './core/guards/auth.guard';

const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: 'profile',
    component: Profile,
    canActivate: [authGuard]
  },
  {
    path: 'pantry',
    component: Pantry,
    canActivate: [authGuard]
  },
  {
    path: 'profile/:id',
    component: Profile
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/home/home.module')
        .then(m => m.HomeModule)
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}

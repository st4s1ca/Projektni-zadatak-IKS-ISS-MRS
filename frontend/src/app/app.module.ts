
import {
  NgModule,
  provideBrowserGlobalErrorListeners
} from '@angular/core';

import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { CoreModule } from './core/core.module';

import { App } from './app.component';
import { Profile } from './profile/profile.component';
import { Pantry } from './profile/pantry/pantry.component';
import { Login } from './auth/login/login.component';
import { Register, AvailabilityValidator } from './auth/register/register.component';
import { Activate } from './auth/activate/activate.component';
import { ForgotPassword } from './auth/forgot-password/forgot-password.component';
import { ResetPassword } from './auth/reset-password/reset-password.component';

import { authInterceptor } from './core/interceptors/auth.interceptor';

@NgModule({
  declarations: [
    App,
    Profile,
    Pantry,
    Login,
    Register,
    AvailabilityValidator,
    Activate,
    ForgotPassword,
    ResetPassword
  ],
  imports: [
    BrowserModule,
    FormsModule,
    AppRoutingModule,
    CoreModule
  ],
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(
      withInterceptors([authInterceptor])
    )
  ],
  bootstrap: [App]
})
export class AppModule {}

import { Component, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { NgForm } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { ResetPasswordErrors } from '../../shared/models/auth.model';

@Component({
  selector: 'app-reset-password',
  standalone: false,
  templateUrl: './reset-password.component.html',
  styleUrl: './reset-password.component.scss'
})
export class ResetPassword {

  private readonly token: string;
  newPassword = '';
  confirmPassword = '';
  isSubmitting = signal(false);
  completed = signal(false);
  invalidLink = signal(false);
  errorMessage = signal('');

  constructor(route: ActivatedRoute, private authService: AuthService) {
    this.token = route.snapshot.fragment || '';
    this.invalidLink.set(!this.token);
  }

  get passwordError(): string {
    if (!this.newPassword.trim() || Array.from(this.newPassword).length < 8) {
      return 'Use at least 8 characters.';
    }
    if (new TextEncoder().encode(this.newPassword).length > 72) {
      return 'Password must not exceed 72 bytes.';
    }
    return '';
  }

  onSubmit(form: NgForm): void {
    if (!form.valid || this.passwordError || this.newPassword !== this.confirmPassword
        || this.isSubmitting() || this.invalidLink() || this.completed()) {
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set('');
    this.authService.resetPassword({
      token: this.token,
      novaLozinka: this.newPassword,
      potvrdaNoveLozinke: this.confirmPassword
    }).subscribe({
      next: () => {
        this.newPassword = '';
        this.confirmPassword = '';
        this.completed.set(true);
        this.isSubmitting.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting.set(false);
        const errors: ResetPasswordErrors = error.status === 400 ? error.error || {} : {};
        if (errors.token) {
          this.newPassword = '';
          this.confirmPassword = '';
          this.invalidLink.set(true);
          return;
        }
        this.errorMessage.set(errors.novaLozinka || errors.potvrdaNoveLozinke
          || 'We could not reset your password. Please try again later.');
      }
    });
  }
}

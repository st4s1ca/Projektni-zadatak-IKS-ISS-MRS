import { Component, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { NgForm } from '@angular/forms';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: false,
  templateUrl: './forgot-password.component.html',
  styleUrl: './forgot-password.component.scss'
})
export class ForgotPassword {

  email = '';
  isSubmitting = signal(false);
  requested = signal(false);
  errorMessage = signal('');

  constructor(private authService: AuthService) {}

  onSubmit(form: NgForm): void {
    if (!form.valid || this.isSubmitting() || this.requested()) {
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set('');

    this.authService.forgotPassword(this.email.trim()).subscribe({
      next: () => {
        this.requested.set(true);
        this.isSubmitting.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(error.status === 400
          ? 'Enter a valid email address.'
          : 'We could not process your request. Please try again later.');
      }
    });
  }
}

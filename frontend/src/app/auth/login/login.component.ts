
import { Component, signal } from '@angular/core';
import { NgForm } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: false,
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class Login {

  korisnickoIme = '';
  lozinka = '';

  isSubmitting = signal(false);
  errorMessage = signal('');

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  onSubmit(form: NgForm): void {

    if (form.invalid || this.isSubmitting()) {
      return;
    }

    const korisnickoIme = this.korisnickoIme.trim();

    if (!korisnickoIme || !this.lozinka) {
      return;
    }

    this.errorMessage.set('');
    this.isSubmitting.set(true);

    this.authService.login({
      korisnickoIme,
      lozinka: this.lozinka
    }).subscribe({

      next: () => {
        this.isSubmitting.set(false);
        this.lozinka = '';

        const returnUrl =
          this.route.snapshot.queryParamMap.get('returnUrl');

        const destination =
            returnUrl?.startsWith('/') &&
            !returnUrl.startsWith('//') &&
            !returnUrl.startsWith('/\\')
                ? returnUrl
                : '/';

        this.router.navigateByUrl(destination);
      },

      error: (error: HttpErrorResponse) => {
        this.isSubmitting.set(false);

        if (error.status === 401) {
          this.errorMessage.set(
            'Invalid username/email or password.'
          );
        } else if (error.status === 0) {
          this.errorMessage.set(
            'Cannot connect to the server.'
          );
        } else {
          this.errorMessage.set(
            'Login failed. Please try again.'
          );
        }
      }

    });
  }
}

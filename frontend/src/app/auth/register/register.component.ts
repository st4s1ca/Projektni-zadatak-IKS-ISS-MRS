import {
  ChangeDetectorRef, Component, Directive, forwardRef, Input, signal
} from '@angular/core';
import {
  AbstractControl, AsyncValidator, NG_ASYNC_VALIDATORS, NgForm, ValidationErrors
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, finalize, map, Observable, of, switchMap, timer } from 'rxjs';

import { AuthService } from '../../core/services/auth.service';
import { RegisterRequest } from '../../shared/models/auth.model';

@Directive({
  selector: '[appAvailable]',
  standalone: false,
  providers: [{
    provide: NG_ASYNC_VALIDATORS,
    useExisting: forwardRef(() => AvailabilityValidator),
    multi: true
  }]
})
export class AvailabilityValidator implements AsyncValidator {

  @Input() appAvailable!: 'korisnickoIme' | 'email';

  constructor(
    private authService: AuthService,
    private changeDetector: ChangeDetectorRef
  ) {}

  validate(control: AbstractControl): Observable<ValidationErrors | null> {
    const field = this.appAvailable;
    const value = control.value?.trim();
    if (!value) {
      return of(null);
    }

    return timer(350).pipe(
      switchMap(() => this.authService.checkAvailability(field, value)),
      map(errors => errors[field] ? { server: errors[field] } : null),
      catchError(() => of({ checkFailed: true })),
      finalize(() => this.changeDetector.markForCheck())
    );
  }
}

@Component({
  selector: 'app-register',
  standalone: false,
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss'
})
export class Register {

  data: RegisterRequest = {
    korisnickoIme: '',
    email: '',
    lozinka: '',
    potvrdaLozinke: ''
  };

  isSubmitting = signal(false);
  registered = signal(false);
  errorMessage = signal('');

  constructor(private authService: AuthService) {}

  get passwordError(): string {
    const password = this.data.lozinka;
    if (!password.trim() || Array.from(password).length < 8) {
      return 'Use at least 8 characters.';
    }
    if (new TextEncoder().encode(password).length > 72) {
      return 'Password must not exceed 72 bytes.';
    }
    return '';
  }

  get passwordsMatch(): boolean {
    return this.data.lozinka === this.data.potvrdaLozinke;
  }

  onSubmit(form: NgForm): void {
    if (!form.valid || this.passwordError || !this.passwordsMatch || this.isSubmitting()) {
      return;
    }

    this.errorMessage.set('');
    this.isSubmitting.set(true);

    this.authService.register({
      ...this.data,
      korisnickoIme: this.data.korisnickoIme.trim()
    }).subscribe({
      next: () => {
        this.data.lozinka = '';
        this.data.potvrdaLozinke = '';
        this.registered.set(true);
        this.isSubmitting.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting.set(false);

        if (error.status === 400 || error.status === 409) {
          let hasFieldError = false;
          for (const field of Object.keys(form.controls)) {
            const message = error.error?.[field];
            if (typeof message === 'string') {
              form.controls[field].setErrors({ server: message });
              hasFieldError = true;
            }
          }
          if (hasFieldError) {
            return;
          }
        }

        this.errorMessage.set(error.status === 503
          ? 'We could not send the activation email. Please try again later.'
          : 'Registration failed. Please try again.');
      }
    });
  }
}

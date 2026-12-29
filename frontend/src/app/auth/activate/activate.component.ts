import { Component, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-activate',
  standalone: false,
  templateUrl: './activate.component.html',
  styleUrl: './activate.component.scss'
})
export class Activate {

  private readonly token: string;
  isSubmitting = signal(false);
  activated = signal(false);
  invalidLink = signal(false);
  errorMessage = signal('');

  constructor(
    route: ActivatedRoute,
    private authService: AuthService
  ) {
    this.token = route.snapshot.fragment || '';
    this.invalidLink.set(!this.token);
  }

  activate(): void {
    if (this.isSubmitting() || this.activated() || this.invalidLink()) {
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set('');

    this.authService.activate(this.token).subscribe({
      next: () => {
        this.activated.set(true);
        this.isSubmitting.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.isSubmitting.set(false);

        if (error.status === 400) {
          this.invalidLink.set(true);
        } else {
          this.errorMessage.set('Activation failed. Please try again.');
        }
      }
    });
  }
}

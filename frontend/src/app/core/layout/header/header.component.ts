
import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-header',
  standalone: false,
  styleUrl: './header.component.scss',
  templateUrl: './header.component.html'
})
export class Header {

  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  onLogout(): void {
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }

}

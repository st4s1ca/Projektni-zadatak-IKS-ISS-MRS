import { Component, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { EMPTY, timer } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';

import { AuthService } from '../../services/auth.service';
import { NotificationService } from '../../services/notification.service';

@Component({
  selector: 'app-header',
  standalone: false,
  styleUrl: './header.component.scss',
  templateUrl: './header.component.html'
})
export class Header {

  readonly auth = inject(AuthService);

  private readonly router = inject(Router);
  private readonly notificationService = inject(NotificationService);

  readonly hasUnreadNotifications = signal(false);

  constructor() {
    effect(onCleanup => {
      const user = this.auth.currentUser();

      this.notificationService.refreshVersion();

      if (!user) {
        this.hasUnreadNotifications.set(false);
        return;
      }

      const subscription = timer(0, 60000).pipe(
        switchMap(() => this.notificationService.getUnreadCount().pipe(catchError(() => EMPTY)))
      ).subscribe(count => {
        this.hasUnreadNotifications.set(count > 0);
      });

      onCleanup(() => subscription.unsubscribe());
    });
  }

  onLogout(): void {
    this.hasUnreadNotifications.set(false);
    this.auth.logout();
    void this.router.navigateByUrl('/login');
  }
}
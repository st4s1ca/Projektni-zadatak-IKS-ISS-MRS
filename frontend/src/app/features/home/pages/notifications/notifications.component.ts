import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Subscription } from 'rxjs';

import { NotificationService } from '../../../../core/services/notification.service';
import { Notification } from '../../../../shared/models/notification.model';
import { translateSystemNotificationTitle, translateSystemNotificationBody } from '../../../../shared/models/utils/system-notifications';

@Component({
  selector: 'app-notifications',
  standalone: false,
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.scss'
})
export class Notifications implements OnInit {

  readonly translateSystemNotificationTitle = translateSystemNotificationTitle;
  readonly translateSystemNotificationBody = translateSystemNotificationBody;

  private readonly notificationService = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);

  private loadSubscription?: Subscription;

  readonly notifications = signal<Notification[]>([]);
  readonly activeTab = signal<'received' | 'sent'>('received');

  readonly selectedNotificationId = signal<number | null>(null);

  readonly loading = signal(false);
  readonly errorMessage = signal('');
  readonly readError = signal('');

  private readonly pendingReads = new Set<number>();

  ngOnInit(): void {
    this.loadNotifications();
  }

  selectTab(tab: 'received' | 'sent'): void {
    if (this.activeTab() === tab) {
      return;
    }

    this.activeTab.set(tab);
    this.selectedNotificationId.set(null);
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.loadSubscription?.unsubscribe();

    this.loading.set(true);
    this.errorMessage.set('');
    this.readError.set('');
    this.notifications.set([]);

    const request = this.activeTab() === 'received' ? this.notificationService.getReceived() : this.notificationService.getSent();

    this.loadSubscription = request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: notifications => {
        this.notifications.set(notifications);
        this.loading.set(false);

        if (this.activeTab() === 'received') {
          this.notificationService.refreshUnreadStatus();
        }
      },
      error: () => {
        this.errorMessage.set('Unable to load notifications.');
        this.loading.set(false);
      }
    });
  }

  toggleNotification(notification: Notification): void {
    this.readError.set('');

    if (this.selectedNotificationId() === notification.id) {
      this.selectedNotificationId.set(null);
      return;
    }

    this.selectedNotificationId.set(notification.id);

    if (this.activeTab() === 'received' && !notification.procitana) {
      this.markAsRead(notification.id);
    }
  }

  markAsRead(id: number): void {
    if (this.pendingReads.has(id)) {
      return;
    }

    this.pendingReads.add(id);

    this.notificationService.markAsRead(id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: updatedNotification => {
        this.pendingReads.delete(id);
        this.notifications.update(list => list.map(notification => notification.id === id ? updatedNotification : notification));
      },
      error: () => {
        this.pendingReads.delete(id);

        if (this.activeTab() === 'received' && this.selectedNotificationId() === id) {
          this.readError.set('Unable to mark this notification as read.');
        }
      }
    });
  }

  isSelected(id: number): boolean {
    return this.selectedNotificationId() === id;
  }
}
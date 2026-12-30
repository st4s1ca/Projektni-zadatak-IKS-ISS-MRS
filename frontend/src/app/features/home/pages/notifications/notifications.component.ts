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
  readonly readErrorId = signal<number | null>(null);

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
    this.readErrorId.set(null);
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
    if (this.isSelected(notification.id)) {
      this.selectedNotificationId.set(null);
      return;
    }

    this.selectedNotificationId.set(notification.id);

    if (this.activeTab() === 'received' && !notification.procitana) {
      this.changeReadStatus(notification, true);
    }
  }

  isPending(id: number): boolean {
    return this.pendingReads.has(id);
  }

  changeReadStatus(notification: Notification, read: boolean): void {
    const id = notification.id;

    if (this.activeTab() !== 'received' || this.isPending(id)) {
      return;
    }

    this.pendingReads.add(id);
    this.readErrorId.set(null);

    this.notificationService.setReadStatus(id, read).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: updated => {
        this.pendingReads.delete(id);

        if (this.activeTab() !== 'received') {
          return;
        }

        if (this.loading()) {
          this.loadNotifications();
          return;
        }

        this.notifications.update(list => list.map(item => item.id === id ? updated : item));
      },
      error: () => {
        this.pendingReads.delete(id);

        if (this.activeTab() === 'received') {
          this.readErrorId.set(id);
        }
      }
    });
  }

  isSelected(id: number): boolean {
    return this.selectedNotificationId() === id;
  }
}
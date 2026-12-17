import { ChangeDetectorRef, Component, EventEmitter, Input, Output } from '@angular/core';
import { AuthService } from '../../../../core/services/auth.service';
import { RecipeCommentService } from '../../../../core/services/recipe-comment.service';
import { RecipeComment } from '../../../../shared/models/recipe-comment.model';

@Component({
  selector: 'app-recipe-comment',
  standalone: false,
  templateUrl: './recipe-comment.component.html',
  styleUrl: './recipe-comment.component.scss'
})
export class RecipeCommentComponent {
  @Input({ required: true }) comment!: RecipeComment;
  @Input({ required: true }) recipeId!: number;
  @Output() changed = new EventEmitter<void>();

  editing = false;
  replying = false;
  editText = '';
  replyText = '';
  editFiles: File[] = [];
  replyFiles: File[] = [];
  busy = false;
  error = '';

  constructor(
    public readonly auth: AuthService,
    private readonly comments: RecipeCommentService,
    private readonly cdr: ChangeDetectorRef
  ) {}

  get isOwner(): boolean {
    return !!this.auth.currentUser() &&
      this.auth.currentUser()?.korisnikId === this.comment.korisnikId;
  }

  startEdit(): void {
    this.editing = !this.editing;
    this.replying = false;
    this.editText = this.comment.tekst;
    this.editFiles = [];
    this.error = '';
  }

  startReply(): void {
    this.replying = !this.replying;
    this.editing = false;
    this.replyText = '';
    this.replyFiles = [];
    this.error = '';
  }

  selectFiles(event: Event, kind: 'edit' | 'reply'): void {
    const input = event.target as HTMLInputElement;
    this.addFiles(Array.from(input.files ?? []), kind);
    input.value = '';
  }

  allowDrop(event: DragEvent): void {
    event.preventDefault();
  }

  dropFiles(event: DragEvent, kind: 'edit' | 'reply'): void {
    event.preventDefault();
    this.addFiles(Array.from(event.dataTransfer?.files ?? []), kind);
  }

  private addFiles(files: File[], kind: 'edit' | 'reply'): void {
    const existing = kind === 'edit' ? this.comment.fotografije.length : 0;
    const current = kind === 'edit' ? this.editFiles : this.replyFiles;
    if (files.some(file => !['image/jpeg', 'image/png'].includes(file.type) || file.size > 3 * 1024 * 1024)) {
      this.error = 'Only JPG/PNG files up to 3 MB are allowed.';
      return;
    }
    if (existing + current.length + files.length > 5) {
      this.error = 'Maximum five photos per comment.';
      return;
    }
    if (kind === 'edit') this.editFiles = [...current, ...files];
    else this.replyFiles = [...current, ...files];
    this.error = '';
    this.cdr.markForCheck();
  }

  removeQueuedFile(index: number, kind: 'edit' | 'reply'): void {
    if (kind === 'edit') this.editFiles = this.editFiles.filter((_, i) => i !== index);
    else this.replyFiles = this.replyFiles.filter((_, i) => i !== index);
  }

  saveEdit(): void {
    if (this.busy || !this.editText.trim()) return;
    this.busy = true;
    this.error = '';
    this.comments.updateComment(this.recipeId, this.comment.id, this.editText, this.editFiles)
      .subscribe({
        next: () => {
          this.busy = false;
          this.editing = false;
          this.editFiles = [];
          this.changed.emit();
          this.cdr.markForCheck();
        },
        error: err => this.fail(err)
      });
  }

  sendReply(): void {
    if (this.busy || !this.replyText.trim()) return;
    this.busy = true;
    this.error = '';
    this.comments.addComment(this.recipeId, this.replyText, this.replyFiles, this.comment.id)
      .subscribe({
        next: () => {
          this.busy = false;
          this.replying = false;
          this.replyText = '';
          this.replyFiles = [];
          this.changed.emit();
          this.cdr.markForCheck();
        },
        error: err => this.fail(err)
      });
  }

  deleteComment(): void {
    if (this.busy || !window.confirm('Delete your comment? Replies will remain visible.')) return;
    this.busy = true;
    this.comments.deleteComment(this.recipeId, this.comment.id).subscribe({
      next: () => {
        this.busy = false;
        this.changed.emit();
        this.cdr.markForCheck();
      },
      error: err => this.fail(err)
    });
  }

  deletePhoto(photoId: number): void {
    if (this.busy) return;
    this.busy = true;
    this.comments.deletePhoto(this.recipeId, this.comment.id, photoId).subscribe({
      next: () => {
        this.busy = false;
        this.changed.emit();
        this.cdr.markForCheck();
      },
      error: err => this.fail(err)
    });
  }

  private fail(err: { status?: number }): void {
    this.busy = false;
    this.error = err.status === 401 || err.status === 403
      ? 'Your session has expired or you are not allowed to edit this comment.'
      : 'Could not save changes. Please try again.';
    this.cdr.markForCheck();
  }
}

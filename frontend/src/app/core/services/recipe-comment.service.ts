import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CommentSort, RecipeComment } from '../../shared/models/recipe-comment.model';

@Injectable({ providedIn: 'root' })
export class RecipeCommentService {
  private readonly base = 'http://localhost:8080/api/recipes';

  constructor(private readonly http: HttpClient) {}

  getComments(recipeId: number, sort: CommentSort = 'newest'): Observable<RecipeComment[]> {
    return this.http.get<RecipeComment[]>(`${this.base}/${recipeId}/comments`, {
      params: { sort }
    });
  }

  addComment(recipeId: number, text: string, files: File[], parentId?: number): Observable<void> {
    const data = this.form(text, files);
    if (parentId != null) data.append('parentId', parentId.toString());
    return this.http.post<void>(`${this.base}/${recipeId}/comments`, data);
  }

  updateComment(recipeId: number, commentId: number, text: string, files: File[]): Observable<void> {
    return this.http.put<void>(`${this.base}/${recipeId}/comments/${commentId}`, this.form(text, files));
  }

  deleteComment(recipeId: number, commentId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${recipeId}/comments/${commentId}`);
  }

  deletePhoto(recipeId: number, commentId: number, photoId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.base}/${recipeId}/comments/${commentId}/photos/${photoId}`
    );
  }

  private form(text: string, files: File[]): FormData {
    const data = new FormData();
    data.append('text', text.trim());
    files.forEach(file => data.append('files', file, file.name));
    return data;
  }
}

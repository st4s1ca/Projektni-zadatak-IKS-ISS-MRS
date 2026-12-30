import { englishUiError } from '../shared/models/utils/ui-messages';

import { Component, signal } from '@angular/core';
import { NgForm } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { of, switchMap, tap } from 'rxjs';

import { ProfileService } from '../core/services/profile.service';
import { RecipeService, ReceptResponse } from '../core/services/recipe.service';
import { AuthService } from '../core/services/auth.service';

import {
  ProfileResponse,
  ProfileUpdateRequest
} from '../shared/models/profile.model';

export interface UserProfile {
  username: string;
  profileImage: string;
  region: string;
  biography?: string;
  recipeCount: number;
}

@Component({
  selector: 'app-profile',
  standalone: false,
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss'
})
export class Profile {

  ownProfile: UserProfile = {
    username: '',
    profileImage: '',
    region: '',
    recipeCount: 0
  };

  profile: UserProfile = this.ownProfile;

  isLoading = signal(false);
  isSaving = signal(false);
  isReadingImage = signal(false);
  isChangingPassword = signal(false);

  isPasswordModalOpen = false;
  currentPassword = '';
  newPassword = '';
  confirmPassword = '';
  passwordError = '';

  profileError = '';
  saveError = '';
  saveMessage = '';

  isEditing = false;
  draftRegion = '';
  draftBiography = '';

  imagePreview = '';
  imageError = '';
  selectedImageFile: File | null = null;

  private loadVersion = 0;
  readonly recipes = signal<ReceptResponse[] | null>(null);
  readonly deleting = signal(false);
  readonly recipeError = signal('');
  readonly recipeMessage = signal('');
  selectedRecipe: ReceptResponse | null = null;

  get isOwnProfile(): boolean {
    return !this.route.snapshot.paramMap.has('id')
      && this.authService.currentUser() !== null;
  }

  constructor(
    router: Router,
    private recipeService: RecipeService,
    private route: ActivatedRoute,
    private profileService: ProfileService,
    private authService: AuthService
  ) {
    const updated = router.currentNavigation()?.extras.state?.['recipeUpdated'] === true;
    this.route.paramMap.subscribe(params => {
      this.recipeMessage.set(updated && !this.loadVersion && this.isOwnProfile
        ? 'Recipe updated successfully.' : '');
      this.recipes.set(null);
      this.recipeError.set('');
      this.selectedRecipe = null;
      this.deleting.set(false);
      const routeId = params.get('id');
      const loggedUser = this.authService.currentUser();

      const id = routeId ?? loggedUser?.korisnikId;

      if (!id) {
        this.loadVersion++;
        this.isLoading.set(false);
        this.profileError = 'Please sign in to view your profile.';
        return;
      }

      this.loadProfile(id);
    });
  }

  private loadProfile(id: string): void {
    const version = ++this.loadVersion;

    this.isLoading.set(true);

    this.profileError = '';
    this.saveError = '';
    this.saveMessage = '';

    this.isEditing = false;
    this.isPasswordModalOpen = false;
    this.clearPasswordFields();
    this.selectedImageFile = null;
    this.imageError = '';
    this.isReadingImage.set(false);

    this.profileService.getById(id).subscribe({
      next: (data) => {
        if (version !== this.loadVersion) {
          return;
        }

        this.applyProfileResponse(data);
        this.isLoading.set(false);
        this.loadRecipes(id, version);
      },

      error: (error) => {
        if (version !== this.loadVersion) {
          return;
        }

        this.profileError = error.status === 404
          ? 'Korisnicki profil nije pronadjen.'
          : 'Greska prilikom ucitavanja profila.';

        this.isLoading.set(false);
      }
    });
  }

  private loadRecipes(id: string, version: number): void {
    this.recipeService.getByAuthorId(id).subscribe({
      next: recipes => {
        if (version !== this.loadVersion) return;
        this.recipes.set(recipes);
        this.profile.recipeCount = recipes.length;
      },
      error: () => {
        if (version === this.loadVersion) {
          this.recipeError.set('Could not load recipes. Please try again.');
        }
      }
    });
  }

  deleteRecipe(): void {
    const recipe = this.selectedRecipe;
    if (!recipe || !this.isOwnProfile || this.deleting() ||
        recipe.autorId !== this.authService.currentUser()?.korisnikId) return;

    const version = this.loadVersion;
    this.deleting.set(true);
    this.recipeError.set('');
    this.recipeMessage.set('');
    this.recipeService.deleteRecipe(recipe.id).subscribe({
      next: () => {
        if (version !== this.loadVersion) return;
        this.deleting.set(false);
        this.selectedRecipe = null;
        const remaining = (this.recipes() ?? []).filter(item => item.id !== recipe.id);
        this.recipes.set(remaining);
        this.profile.recipeCount = remaining.length;
        this.recipeMessage.set('Recipe deleted successfully.');
      },
      error: (error: HttpErrorResponse) => {
        if (version !== this.loadVersion) return;
        this.deleting.set(false);
        if (error.status === 404 && recipe.autorId) {
          this.recipeError.set('This recipe no longer exists.');
          this.loadRecipes(recipe.autorId, version);
        } else if (error.status === 401) {
          this.recipeError.set('Please sign in again to delete recipes.');
        } else if (error.status === 403) {
          this.recipeError.set('Only the author can delete this recipe.');
        } else {
          this.recipeError.set('Could not delete the recipe. Please try again.');
        }
      }
    });
  }

  private applyProfileResponse(data: ProfileResponse): void {
    const loadedProfile: UserProfile = {
      username: data.korisnickoIme,
      profileImage: data.fotografija ?? '',
      region: data.region,
      biography: data.biografija ?? undefined,
      recipeCount: data.brojObjavljenihRecepata
    };

    this.profile = loadedProfile;

    if (this.isOwnProfile) {
      this.ownProfile = loadedProfile;
    }
  }

  startEditing(): void {
    if (
      !this.isOwnProfile ||
      this.isLoading() ||
      this.isSaving() ||
      this.isPasswordModalOpen ||
      this.isChangingPassword()
    ) {
      return;
    }

    this.draftRegion = this.profile.region;
    this.draftBiography = this.profile.biography ?? '';

    this.imagePreview = this.profile.profileImage;
    this.selectedImageFile = null;

    this.imageError = '';
    this.saveError = '';
    this.saveMessage = '';

    this.isEditing = true;
  }

  cancelEditing(): void {
    if (this.isSaving()) {
      return;
    }

    this.isEditing = false;

    this.selectedImageFile = null;
    this.imagePreview = '';
    this.imageError = '';
    this.saveError = '';

    this.isReadingImage.set(false);
  }

  openPasswordModal(): void {
    if (
      !this.isOwnProfile ||
      this.isLoading() ||
      this.isEditing ||
      this.isSaving() ||
      this.isChangingPassword()
    ) {
      return;
    }

    this.clearPasswordFields();
    this.saveMessage = '';
    this.isPasswordModalOpen = true;
  }

  closePasswordModal(): void {
    if (this.isChangingPassword()) {
      return;
    }

    this.isPasswordModalOpen = false;
    this.clearPasswordFields();
  }

  private clearPasswordFields(): void {
    this.currentPassword = '';
    this.newPassword = '';
    this.confirmPassword = '';
    this.passwordError = '';
  }

  changePassword(form: NgForm): void {
    if (
      !this.isOwnProfile ||
      !this.isPasswordModalOpen ||
      this.isChangingPassword() ||
      form.invalid
    ) {
      return;
    }

    this.passwordError = '';

    if (!this.currentPassword.trim()) {
      this.passwordError = 'Enter your current password.';
      return;
    }

    if (this.newPassword.length < 8) {
      this.passwordError = 'New password must be at least 8 characters.';
      return;
    }

    if (new TextEncoder().encode(this.newPassword).length > 72) {
      this.passwordError = 'New password must not exceed 72 bytes.';
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.passwordError = 'New password and confirmation do not match.';
      return;
    }

    if (this.currentPassword === this.newPassword) {
      this.passwordError = 'Choose a password different from the current one.';
      return;
    }

    this.isChangingPassword.set(true);

    this.profileService.changeMyPassword({
      trenutnaLozinka: this.currentPassword,
      novaLozinka: this.newPassword,
      potvrdaNoveLozinke: this.confirmPassword
    }).subscribe({
      next: () => {
        this.isChangingPassword.set(false);
        this.isPasswordModalOpen = false;
        this.clearPasswordFields();
        form.resetForm();
        this.saveMessage = 'Password changed successfully.';
      },
      error: (error: HttpErrorResponse) => {
        this.isChangingPassword.set(false);

        if (error.status === 401) {
          this.passwordError = 'Your session has expired. Please sign in again.';
        } else if (error.status === 0) {
          this.passwordError = 'Cannot connect to the server.';
        } else if (typeof error.error?.error === 'string') {
          this.passwordError = englishUiError(error.error.error, 'Could not change your password. Please try again.');
        } else {
          this.passwordError = 'Could not change your password. Please try again.';
        }
      }
    });
  }

  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    if (
      !file ||
      !this.isOwnProfile ||
      !this.isEditing ||
      this.isSaving()
    ) {
      return;
    }

    const allowedTypes = [
      'image/jpeg',
      'image/png'
    ];

    if (!allowedTypes.includes(file.type)) {
      this.imageError = 'Only JPG and PNG images are allowed.';
      this.selectedImageFile = null;
      this.imagePreview = this.profile.profileImage;
      input.value = '';
      return;
    }

    if (file.size > 2 * 1024 * 1024) {
      this.imageError = 'Image must not exceed 2 MB.';
      this.selectedImageFile = null;
      this.imagePreview = this.profile.profileImage;
      input.value = '';
      return;
    }

    this.selectedImageFile = file;
    this.imageError = '';

    this.isReadingImage.set(true);

    const reader = new FileReader();

    reader.onload = () => {
      if (
        this.isEditing &&
        this.selectedImageFile === file &&
        typeof reader.result === 'string'
      ) {
        this.imagePreview = reader.result;
      }

      this.isReadingImage.set(false);
    };

    reader.onerror = () => {
      if (this.selectedImageFile === file) {
        this.imageError = 'Could not read the image.';
        this.selectedImageFile = null;
        this.imagePreview = this.profile.profileImage;
      }

      this.isReadingImage.set(false);
    };

    reader.readAsDataURL(file);
    input.value = '';
  }

  saveEditing(form: NgForm): void {
    if (
      !this.isOwnProfile ||
      !this.isEditing ||
      this.isSaving() ||
      this.isReadingImage() ||
      form.invalid ||
      !!this.imageError
    ) {
      return;
    }

    const region = this.draftRegion.trim();
    const biography = this.draftBiography.trim();

    if (
      region.length < 2 ||
      region.length > 60 ||
      biography.length > 300
    ) {
      this.saveError = 'Please check the entered information.';
      return;
    }

    const update: ProfileUpdateRequest = {
      region,
      biografija: biography || null
    };

    const file = this.selectedImageFile;
    let profileUpdated = false;

    this.saveError = '';
    this.saveMessage = '';

    this.isSaving.set(true);

    this.profileService.updateMyProfile(update)
      .pipe(
        tap(updatedProfile => {
          profileUpdated = true;
          this.applyProfileResponse(updatedProfile);
        }),

        switchMap(updatedProfile => {
          if (file) {
            return this.profileService.uploadProfilePhoto(file);
          }

          return of(updatedProfile);
        })
      )
      .subscribe({
        next: (savedProfile) => {
          this.applyProfileResponse(savedProfile);

          this.isEditing = false;
          this.selectedImageFile = null;
          this.imagePreview = '';

          this.saveMessage =
            'Profile successfully saved on the server.';

          this.isSaving.set(false);
        },

        error: (error) => {
          const message = error.status === 401
            ? 'Authentication is required.'
            : error.status === 403
              ? 'Access denied.'
              : error.status === 0
                ? 'Cannot connect to the server.'
                : typeof error.error?.error === 'string'
                  ? englishUiError(error.error.error, 'Could not save profile changes.')
                  : 'Could not save profile changes.';

          this.saveError = profileUpdated
            ? `Profile details were saved, but photo upload failed. ${message}`
            : message;

          this.isSaving.set(false);
        }
      });
  }
}

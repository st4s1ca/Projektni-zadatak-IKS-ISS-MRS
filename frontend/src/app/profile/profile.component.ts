
import { Component, signal } from '@angular/core';
import { NgForm } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { of, switchMap, tap } from 'rxjs';

import { ProfileService } from '../core/services/profile.service';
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

  // Testni korisnik za lokalnu demonstraciju
  private readonly markoId =
    '10000000-0000-4000-8000-000000000002';

  ownProfile: UserProfile = {
    username: '',
    profileImage: '',
    region: '',
    recipeCount: 0
  };

  profile: UserProfile = this.ownProfile;

  // Signali
  isLoading = signal(false);
  isSaving = signal(false);
  isReadingImage = signal(false);

  // Poruke
  profileError = '';
  saveError = '';
  saveMessage = '';

  // Modal i forma
  isEditing = false;
  draftRegion = '';
  draftBiography = '';

  // Fotografija
  imagePreview = '';
  imageError = '';
  selectedImageFile: File | null = null;

  private loadVersion = 0;

  // /profile - sopstveni profil (Marko)
  // /profile/:id - pregled drugog profila
  get isOwnProfile(): boolean {
    return !this.route.snapshot.paramMap.has('id');
  }

  constructor(
    private route: ActivatedRoute,
    private profileService: ProfileService
  ) {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id') ?? this.markoId;
      this.loadProfile(id);
    });
  }

  // Ucitavanje profila sa servera
  private loadProfile(id: string): void {
    const version = ++this.loadVersion;

    this.isLoading.set(true);

    this.profileError = '';
    this.saveError = '';
    this.saveMessage = '';

    this.isEditing = false;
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

  // Pretvaranje backend odgovora u frontend model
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

  // Otvaranje modala
  startEditing(): void {
    if (
      !this.isOwnProfile ||
      this.isLoading() ||
      this.isSaving()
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

  // Zatvaranje modala bez cuvanja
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

  // Izbor i pregled profilne fotografije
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

  // Cuvanje izmena na backendu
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

    // Prvo PUT za region i biografiju
    this.profileService.updateMyProfile(update)
      .pipe(
        tap(updatedProfile => {
          profileUpdated = true;
          this.applyProfileResponse(updatedProfile);
        }),

        // Zatim POST ako je izabrana fotografija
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
                  ? error.error.error
                  : 'Could not save profile changes.';

          this.saveError = profileUpdated
            ? `Profile details were saved, but photo upload failed. ${message}`
            : message;

          this.isSaving.set(false);
        }
      });
  }
}

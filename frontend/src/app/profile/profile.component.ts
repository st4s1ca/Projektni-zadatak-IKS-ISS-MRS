
import { Component ,signal} from '@angular/core';
import { NgForm } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ProfileService } from '../core/services/profile.service';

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
  styleUrl: './profile.component.scss',
  templateUrl: './profile.component.html',
})
export class Profile {

  // Testni sopstveni profil - dok ne implementiramo prijavu
  ownProfile: UserProfile = {
    username: 'marko123',
    profileImage: '/images/marko_avatar.png',
    region: 'Vojvodina',
    biography: 'Volim da kuvam i isprobavam nove recepte.',
    recipeCount: 5,
  };

  profile: UserProfile = this.ownProfile;

  // Stanje ucitavanja profila sa servera
  isLoading = signal(false);
  profileError = '';

  // Lokalna forma za izmenu profila (T7a)
  isEditing = false;
  draftRegion = '';
  draftBiography = '';
  imagePreview = '';
  imageError = '';
  saveMessage = '';

  get isOwnProfile(): boolean {
  return !this.route.snapshot.paramMap.has('id');
}

  constructor(
    private route: ActivatedRoute,
    private profileService: ProfileService
  ) {
    this.route.paramMap.subscribe(params => {
      const routeId = params.get('id');
      const id = routeId ?? '10000000-0000-4000-8000-000000000002';

      this.isEditing = false;
      this.imageError = '';
      this.saveMessage = '';
      this.profileError = '';

      

      // /profile/:id - ucitavanje profila sa backenda
      this.isLoading.set(true);

      this.profileService.getById(id).subscribe({
        next: (data) => {
          this.profile = {
            username: data.korisnickoIme,
            profileImage: data.fotografija ?? '',
            region: data.region,
            biography: data.biografija ?? undefined,
            recipeCount: data.brojObjavljenihRecepata
          };

          this.isLoading.set(false);
        },

        error: (error) => {
          this.isLoading.set(false);

          this.profileError = error.status === 404
            ? 'Korisnicki profil nije pronadjen.'
            : 'Greska prilikom ucitavanja profila.';
        }
      });
    });
  }

  // Otvaranje forme za izmenu profila
  startEditing(): void {
    if (!this.isOwnProfile) return;

    this.draftRegion = this.ownProfile.region;
    this.draftBiography = this.ownProfile.biography ?? '';
    this.imagePreview = this.ownProfile.profileImage;

    this.imageError = '';
    this.saveMessage = '';
    this.isEditing = true;
  }

  // Otkazivanje izmena
  cancelEditing(): void {
    this.isEditing = false;
    this.imageError = '';
  }

  // Izbor i lokalni pregled profilne slike
  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    if (!file || !this.isEditing || !this.isOwnProfile) {
      return;
    }

    const allowedTypes = [
      'image/png',
      'image/jpeg',
      'image/webp'
    ];

    if (!allowedTypes.includes(file.type)) {
      this.imageError = 'Choose a PNG, JPG or WEBP image.';
      input.value = '';
      return;
    }

    if (file.size > 3 * 1024 * 1024) {
      this.imageError = 'The image must be smaller than 3 MB.';
      input.value = '';
      return;
    }

    const reader = new FileReader();

    reader.onload = () => {
      if (
        this.isEditing &&
        this.isOwnProfile &&
        typeof reader.result === 'string'
      ) {
        this.imagePreview = reader.result;
        this.imageError = '';
      }
    };

    reader.onerror = () => {
      this.imageError =
        'Could not read the selected image. Please try another.';
    };

    reader.readAsDataURL(file);
    input.value = '';
  }

  // Lokalno cuvanje izmena bez API-ja
  saveEditing(form: NgForm): void {
    if (
      !this.isOwnProfile ||
      !this.isEditing ||
      form.invalid ||
      this.imageError
    ) {
      return;
    }

    const region = this.draftRegion.trim();

    if (region.length < 2) {
      return;
    }

    this.ownProfile = {
      ...this.ownProfile,
      region,
      biography: this.draftBiography.trim() || undefined,
      profileImage: this.imagePreview,
    };

    this.profile = this.ownProfile;
    this.isEditing = false;

    this.saveMessage =
      'Changes saved locally. They will reset when the page is refreshed.';
  }
}

/**
 * Formats messages supplied by the server for the English-language interface.
 * Does not modify stored data or any content created by users.
 */
const knownMessages: Record<string, string> = {
  'Naziv već postoji': 'A record with this name already exists.',
  'Naziv već postoji ili kategoriju koriste postojeće namirnice.':
    'This category name already exists, or the category is used by existing ingredients.',
  'Izabrana kategorija ne postoji.': 'The selected category does not exist.',
  'Predlog kategorije nije pronađen.': 'Category suggestion not found.',
  'Ovaj predlog je već obrađen.': 'This suggestion has already been reviewed.',
  'Naziv kategorije je obavezan.': 'Category name is required.',
  'Naziv kategorije ne sme imati više od 100 znakova.': 'Category name must not exceed 100 characters.',
  'Naziv alergena je obavezan.': 'Allergen name is required.',
  'Naziv alergena ne sme imati više od 100 znakova.': 'Allergen name must not exceed 100 characters.',
  'Naziv tipa obroka je obavezan.': 'Meal type name is required.',
  'Naziv tipa jela je obavezan.': 'Dish type name is required.',
  'Naziv tipa ishrane je obavezan.': 'Diet type name is required.',
  'Notifikacija nije pronađena.': 'Notification not found.',
  'Korisnik nije pronađen.': 'User not found.',
  'Podaci za promenu lozinke su obavezni.': 'Password change details are required.',
  'Podaci za izmenu nisu poslati.': 'No updated profile data was provided.',
  'Nije moguće istovremeno dodati i ukloniti glavnu fotografiju.':
    'You cannot add and remove the main photo at the same time.',
  'Broj priloženih fotografija ne odgovara galeriji.':
    'The number of uploaded photos does not match the gallery.',
  'Fotografija ne pripada receptu ili je navedena više puta.':
    'A photo does not belong to this recipe or was selected more than once.',
  'Ista namirnica može se dodati samo jednom.': 'Each ingredient can be added only once.',
  'Izabrana namirnica ne postoji.': 'The selected ingredient does not exist.',
  'Neispravan link ka videu.': 'Invalid video link.',
  'Naziv recepta je obavezan.': 'Recipe name is required.',
  'Naziv ne sme imati vise od 255 znakova.': 'The name must not exceed 255 characters.',
  'Neispravan zahtev.': 'Invalid request.',
  'Neispravan format podataka recepta. Proverite količine i merne jedinice.':
    'Invalid recipe data. Check ingredient quantities and units.',
  'Izmena nije moguća zbog konflikta u bazi.':
    'The change could not be saved because of a data conflict.'
};

const serbianText = /[čćđšž]|\b(?:naziv|nije|niste|mora|morate|može|moguce|moguće|postoji|podaci|korisnik|kolicina|količina|fotografija|recepta|namirnica|greške|greška|samo|predlog|kategorije|alergena|prijava|izmena|lozinke|lozinka|unos|zahtev|izabrana|došlo|doslo|čuvanje|uklanjanje)\b/i;

export function englishUiError(value: unknown, fallback: string): string {
  if (typeof value !== 'string' || !value.trim()) return fallback;
  const message = value.trim();
  return knownMessages[message] ?? (serbianText.test(message) ? fallback : message);
}

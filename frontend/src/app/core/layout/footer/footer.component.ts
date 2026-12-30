import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: false,
  styleUrl: './footer.component.scss',
  templateUrl: './footer.component.html',
})
export class Footer {
  readonly currentYear = new Date().getFullYear();
}

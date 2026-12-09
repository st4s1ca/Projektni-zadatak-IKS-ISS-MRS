
import { Component, inject } from '@angular/core';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-header',
  standalone: false,
  styleUrl: './header.component.scss',
  templateUrl: './header.component.html'
})
export class Header {

  readonly auth = inject(AuthService);

}

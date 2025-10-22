import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-homepage', // tag for homepage
  standalone: true,
  imports: [RouterModule, CommonModule],
  templateUrl: './homepage.component.html',
  styleUrls: ['./homepage.component.css']
})
export class HomepageComponent {
  // store current year to display in footer
  currentYear = new Date().getFullYear();
    isLoggedIn$: Observable<any>;

  constructor(private auth: AuthService) {
    this.isLoggedIn$ = this.auth.user$; // truthy when logged in
  }

  logout() {
    this.auth.logout();
  }
}

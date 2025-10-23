import { Component, inject } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-homepage', // tag for homepage
  standalone: true,
  imports: [RouterModule, CommonModule],
  templateUrl: './homepage.component.html',
  styleUrls: ['./homepage.component.css']
})
export class HomepageComponent {
  //auth stuff
  private auth = inject(AuthService);
  isLoggedIn$ = this.auth.isLoggedIn$;
  isManager$  = this.auth.isManager$;
  isHelper$   = this.auth.isHelper$;
  
  // store current year to display in footer
  currentYear = new Date().getFullYear();

  logout() {
    this.auth.logout();
  }

  
}

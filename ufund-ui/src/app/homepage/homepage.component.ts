import { Component, inject } from '@angular/core';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-homepage', // Custom HTML tag used to render this component
  standalone: true,         // Standalone component (no NgModule needed)
  imports: [RouterModule, CommonModule], // Enables *ngIf, *ngFor, and routing links in the template
  templateUrl: './homepage.component.html',
  styleUrls: ['./homepage.component.css']
})
export class HomepageComponent {

  // --- Authentication state management ---
  // Using Angular's `inject()` function to retrieve the AuthService instance
  private auth = inject(AuthService);

  /**
   * Reactive authentication observables exposed from AuthService.
   * These are typically BehaviorSubjects or Observables that emit 
   * the current authentication and role states in real time.
   */
  isLoggedIn$ = this.auth.isLoggedIn$;  // Emits true/false depending on user login state
  isManager$  = this.auth.isManager$;   // Emits true if the current user has the "manager" role
  isHelper$   = this.auth.isHelper$;    // Emits true if the current user has the "helper" role

  /**
   * Store the current year (for dynamic display in the footer or copyright notice).
   * This updates automatically each time the component is instantiated.
   */
  currentYear = new Date().getFullYear();

  /**
   * Logs out the current user by delegating to AuthService.
   * Typically this will clear authentication tokens, reset state,
   * and redirect to a public or login route.
   */
  logout() {
    this.auth.logout();
  }
}

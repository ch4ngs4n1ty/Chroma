import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../user.service';
import { AuthService } from '../auth.service';

/**
 * The LoginComponent handles user authentication.
 * It presents a login form, validates credentials through AuthService,
 * and navigates the user to the homepage upon success.
 */
@Component({
  selector: 'app-login',
  standalone: true,
  // Import common Angular directives and modules used in the template
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  /**
   * Holds the form data for username and password.
   * Bound to the login form using Angular’s two-way data binding (ngModel).
   */
  form = { username: '', password: '' };

  /**
   * Stores an error message to display in the UI when login fails.
   */
  error = '';

  /**
   * Injects AuthService for authentication logic and Router for navigation.
   *
   * @param auth   The authentication service that verifies user credentials.
   * @param router The Angular router used for navigation after login.
   */
  constructor(private auth: AuthService, private router: Router) {}

  /**
   * Handles the form submission event.
   * - Clears any previous error message.
   * - Calls AuthService.login() with trimmed username and password.
   * - If successful, navigates to the homepage.
   * - Displays an error message if login fails.
   */
  onSubmit() {
    this.error = ''; // Reset any prior error state

    this.auth.login(this.form.username.trim(), this.form.password).subscribe({
      // Success handler
      next: (user) => {
        if (!user) {
          // No user returned → invalid credentials
          this.error = 'Invalid username or password';
          return;
        }
        // Redirect to home page upon successful login
        this.router.navigate(['/home']);
      },
      // Error handler (network/server issues)
      error: (e) => {
        this.error = 'Login failed. Please try again.';
        console.error(e);
      }
    });
  }

  /**
   * Navigates the user back to the homepage without logging in.
   */
  goHome() {
    this.router.navigate(['/home']);
  }
}

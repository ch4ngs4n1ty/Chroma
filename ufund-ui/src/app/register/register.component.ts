import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../user.service';

/**
 * The RegisterComponent handles new user registration.
 * It validates form input (including password confirmation and reserved usernames)
 * and interacts with the backend via UserService to create new accounts.
 */
@Component({
  selector: 'app-register',
  standalone: true,
  // Import Angular modules and directives used in the HTML template
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  /**
   * Form object holding user-entered registration data.
   * Bound to the form using [(ngModel)] in the template.
   */
  form = { username: '', email: '', password: '', confirm: '' };

  /**
   * Indicates whether a registration request is in progress.
   * Useful for disabling the form or showing a loading state.
   */
  saving = false;

  /**
   * Stores an error message to display in the template when registration fails.
   */
  error = '';

  /**
   * Injects dependencies:
   * - UserService handles API communication for creating users.
   * - Router is used to navigate between pages.
   */
  constructor(private users: UserService, private router: Router) {}

  /**
   * Handles registration form submission.
   * Performs client-side validation before calling the API:
   *  - Ensures passwords match
   *  - Prevents the reserved username "admin"
   *  - Sends valid data to UserService for backend creation
   */
  onSubmit() {
    this.error = ''; // Reset any previous error message

    // Validate matching passwords
    if (this.form.password !== this.form.confirm) {
      this.error = 'Passwords do not match';
      return;
    }

    // Prevent reserved username
    if (this.form.username.trim().toLowerCase() === 'admin') {
      this.error = "Username 'admin' is reserved.";
      return;
    }

    this.saving = true; // Start loading state

    // Call backend via UserService
    this.users.createUser({
      username: this.form.username.trim(),
      email: this.form.email.trim(),
      password: this.form.password,
      role: 'user' // Default role for newly registered users
    }).subscribe({
      // Handle success
      next: () => {
        this.saving = false;
        // Navigate to login page upon successful registration
        this.router.navigate(['/login']);
      },
      // Handle backend or network error
      error: (e) => {
        this.saving = false;
        // Backend may send { error: "..." } with status 409 (conflict)
        const msg = e?.error?.error || 'Failed to register. Please try again.';
        this.error = msg;
        console.error(e);
      }
    });
  }
}

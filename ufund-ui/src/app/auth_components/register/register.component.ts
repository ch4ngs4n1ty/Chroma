// Import core Angular and third-party modules
import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';

// Define the component metadata and dependencies
@Component({
  selector: 'app-register',                     // The component tag used in HTML templates
  standalone: true,                             // Enables standalone component (no need for NgModule)
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule], // Required Angular features
  templateUrl: './register.component.html',      // HTML template file
  styleUrls: ['./register.component.css']        // Associated CSS file
})
export class RegisterComponent {

  // Object representing the form fields
  form = { username: '', email: '', password: '', confirm: '' };

  // UI state flags
  saving = false;   // Indicates when registration is in progress (used to disable form/button)
  error = '';       // Stores any validation or API error messages to display to the user

  // Inject the UserService (for backend interaction) and Router (for navigation)
  constructor(private users: UserService, private router: Router) {}

  // Triggered when the registration form is submitted
  onSubmit() {
    this.error = ''; // Reset any previous error messages

    // Extract and trim input fields to remove leading/trailing whitespace
    const username = this.form.username.trim();
    const email = this.form.email.trim();
    const password = this.form.password;

    // ----------------
    // CLIENT VALIDATION
    // ----------------

    // Ensure username length is valid
    if (username.length < 3) {
      this.error = 'Username must be at least 3 characters long.';
      return;
    }

    // Ensure password length is valid
    if (password.length < 3) {
      this.error = 'Password must be at least 3 characters long.';
      return;
    }

    // Ensure passwords match
    if (password !== this.form.confirm) {
      this.error = 'Passwords do not match.';
      return;
    }

    // Basic email format check (simple regex pattern)
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailPattern.test(email)) {
      this.error = 'Invalid email format. Use format: example@domain.com';
      return;
    }

    // Prevent using reserved usernames
    if (username.toLowerCase() === 'admin') {
      this.error = "Username 'admin' is reserved.";
      return;
    }

    // If all validations pass, begin the registration process
    this.saving = true; // Activates loading indicator (e.g., disable button)

    // ------------------
    // BACKEND CALL (API)
    // ------------------

    // Call the UserService to create a new user
    this.users.createUser({
      username,
      email,
      password,
      role: 'HELPER',   // Default user role (server may normalize it)
      // id omitted: server assigns one automatically
      // shoppingCart omitted: server creates an empty one
    } as any).subscribe({

      // Handle success
      next: () => {
        this.saving = false;
        // Navigate to login page with a query parameter indicating successful registration
        this.router.navigate(['/login'], { queryParams: { registered: 'true' } });
      },

      // Handle error from backend
      error: (e) => {
        this.saving = false;
        // Extract server error message or fall back to a default
        const msg = e?.error?.error || 'Failed to register. Please try again.';
        this.error = msg;
        // Log full error for debugging
        console.error(e);
      }
    });
  }
}

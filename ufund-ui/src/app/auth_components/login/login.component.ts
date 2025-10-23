import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { NgIf, CommonModule } from '@angular/common';

@Component({
  selector: 'app-login', // Component selector used in HTML
  standalone: true, // This component is standalone (doesn't need a module)
  imports: [FormsModule, RouterModule, NgIf, CommonModule], // Required Angular modules
  templateUrl: './login.component.html', // Path to the component's HTML template
  styleUrls: ['./login.component.css'] // Path to the component's CSS file
})
export class LoginComponent {
  // Form model for username and password
  form = { username: '', password: '' };

  // Error message for login failures
  error = '';

  // Success message (e.g., after registration)
  successMsg = '';

  constructor(
    private auth: AuthService, // Inject authentication service
    private router: Router, // Inject router for navigation
    private route: ActivatedRoute // To read query parameters
  ) {}

  ngOnInit() {
    // Check query parameters for a "registered" flag (e.g., after signup)
    this.route.queryParams.subscribe(params => {
      const q = (params['registered'] ?? '').toString().trim().toLowerCase();
      if (q === 'true' || q === '1' || q === 'yes') {
        this.successMsg = 'Registration successful! You can now log in.';
        // Clear the query params after showing the success message
        this.router.navigate([], { relativeTo: this.route, queryParams: {}, replaceUrl: true });
      }
    });

    // Also check navigation state for a "registered" flag
    const st = (history.state?.registered ?? '').toString().trim().toLowerCase();
    if (st === 'true') {
      this.successMsg = 'Registration successful! You can now log in.';
    }
  }

  // Called when the login form is submitted
  onSubmit() {
    this.error = '';

    // Attempt login using AuthService
    this.auth.login(this.form.username.trim(), this.form.password).subscribe({
      next: (user) => {
        if (!user) {
          // If no user returned, show error
          this.error = 'Invalid username or password';
          return;
        }
        // On success, navigate to home page
        this.router.navigate(['/home']);
      },
      // Handle any login errors
      error: () => { this.error = 'Login failed. Please try again.'; }
    });
  }

  // Navigate manually to the home page
  goHome() {
    this.router.navigate(['/home']);
  }
}

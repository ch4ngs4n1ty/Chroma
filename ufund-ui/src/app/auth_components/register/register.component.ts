import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  form = { username: '', email: '', password: '', confirm: '' };
  saving = false;
  error = '';

  constructor(private users: UserService, private router: Router) {}

  onSubmit() {
    this.error = '';

    const username = this.form.username.trim();
    const email = this.form.email.trim();
    const password = this.form.password;

    if (username.length < 3) { this.error = 'Username must be at least 3 characters long.'; return; }
    if (password.length < 3) { this.error = 'Password must be at least 3 characters long.'; return; }
    if (password !== this.form.confirm) { this.error = 'Passwords do not match.'; return; }

    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailPattern.test(email)) { this.error = 'Invalid email format. Use format: example@domain.com'; return; }
    if (username.toLowerCase() === 'admin') { this.error = "Username 'admin' is reserved."; return; }

    this.saving = true;

    this.users.createUser({
      username,
      email,
      password,
      role: 'HELPER'   // <-- send HELPER (server also normalizes)
      // id omitted: server assigns the next numeric string
      // shoppingCart omitted: server creates empty cart
    } as any).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/login'], { queryParams: { registered: 'true' } });
      },
      error: (e) => {
        this.saving = false;
        const msg = e?.error?.error || 'Failed to register. Please try again.';
        this.error = msg;
        console.error(e);
      }
    });
  }
}

import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../user.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule ],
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
    if (this.form.password !== this.form.confirm) {
      this.error = 'Passwords do not match';
      return;
    }
    if (this.form.username.trim().toLowerCase() === 'admin') {
      this.error = "Username 'admin' is reserved.";
      return;
    }

    this.saving = true;
    this.users.createUser({
      username: this.form.username.trim(),
      email: this.form.email.trim(),
      password: this.form.password,
      role: 'user'
    }).subscribe({
      next: () => {
        this.saving = false;
        this.router.navigate(['/login']);
      },
      error: (e) => {
        this.saving = false;
        // Backend sends { error: "..." } with 409
        const msg = e?.error?.error || 'Failed to register. Please try again.';
        this.error = msg;
        console.error(e);
      }
    });
  }
}
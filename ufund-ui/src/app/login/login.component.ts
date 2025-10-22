import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../user.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule, FormsModule ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  form = { username: '', password: '' };
  error = '';

  constructor(private users: UserService, private router: Router) {}

  onSubmit() {
    this.error = '';
    this.users.login(this.form.username.trim(), this.form.password).subscribe({
      next: (user) => {
        if (!user) {
          this.error = 'Invalid username or password';
          return;
        }
        // store minimal session (TEMP). Replace with JWT later.
        localStorage.setItem('user', JSON.stringify({ id: user.id, username: user.username, role: user.role }));
        this.router.navigate(['/home']);
      },
      error: (e) => {
        this.error = 'Login failed. Please try again.';
        console.error(e);
      }
    });
  }

  goHome() {
    this.router.navigate(['/home']);
  }
}
import { Component } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { UserService } from '../user.service';
import { AuthService } from '../auth.service';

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

  constructor(private auth: AuthService, private router: Router) {}

  onSubmit() {
    this.error = '';
    this.auth.login(this.form.username.trim(), this.form.password).subscribe({
      next: (user) => {
        if (!user) {
          this.error = 'Invalid username or password';
          return;
        }
        this.router.navigate(['/home']);
      },
      error: (e) => {
        this.error = 'Login failed. Please try again.';
        console.error(e);
      }
    });
  }

  goHome() { this.router.navigate(['/home']); }
}
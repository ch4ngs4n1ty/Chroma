import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { AuthService } from '../auth.service';
import { NgIf, CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterModule, NgIf, CommonModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  form = { username: '', password: '' };
  error = '';
  successMsg = '';

  constructor(
    private auth: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      const q = (params['registered'] ?? '').toString().trim().toLowerCase();
      if (q === 'true' || q === '1' || q === 'yes') {
        this.successMsg = 'Registration successful! You can now log in.';
        this.router.navigate([], { relativeTo: this.route, queryParams: {}, replaceUrl: true });
      }
    });

    const st = (history.state?.registered ?? '').toString().trim().toLowerCase();
    if (st === 'true') {
      this.successMsg = 'Registration successful! You can now log in.';
    }
  }

  onSubmit() {
    this.error = '';
    this.auth.login(this.form.username.trim(), this.form.password).subscribe({
      next: (user) => {
        if (!user) { this.error = 'Invalid username or password'; return; }
        this.router.navigate(['/home']);
      },
      error: () => { this.error = 'Login failed. Please try again.'; }
    });
  }

  goHome() { this.router.navigate(['/home']); }
}

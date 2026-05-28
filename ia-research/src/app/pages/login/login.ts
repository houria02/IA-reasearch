import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth';

@Component({ selector: 'app-login', standalone: false, templateUrl: './login.html', styleUrl: './login.scss' })
export class LoginComponent {
  mode: 'login' | 'register' = 'login';
  username = ''; email = ''; password = '';
  loading = false; error = '';

  constructor(private auth: AuthService, private router: Router) {
    if (this.auth.isLoggedIn()) this.router.navigate(['/dashboard']);
  }

  submit() {
    this.error = ''; this.loading = true;
    const obs = this.mode === 'login'
      ? this.auth.login({ username: this.username, password: this.password })
      : this.auth.register({ username: this.username, email: this.email, password: this.password });

    obs.subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: (e) => { this.error = e.error?.message || 'Authentication failed'; this.loading = false; }
    });
  }
}

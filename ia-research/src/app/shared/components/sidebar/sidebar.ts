import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { AuthService } from '../../../core/services/auth';

@Component({
  selector: 'app-sidebar',
  standalone: false,
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.scss'
})
export class SidebarComponent implements OnInit {
  username = '';
  role = '';
  isAdmin = false;
  userInitial = '';
  roleBadge = 'user';

  constructor(private auth: AuthService, private cdr: ChangeDetectorRef) {}

  ngOnInit() {
    const user = this.auth.currentUser;
    if (user) {
      this.username = user.username;
      this.role = user.role;
      this.isAdmin = user.role === 'ADMIN';
      this.userInitial = user.username.charAt(0).toUpperCase();
      this.roleBadge = user.role === 'ADMIN' ? 'admin' : user.role === 'MODERATOR' ? 'mod' : 'user';
      this.cdr.detectChanges();
    }
  }

  logout() { this.auth.logout(); }
}
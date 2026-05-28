import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { AnnouncementService } from '../../core/services/announcement';
import { AuthService } from '../../core/services/auth';
import { Announcement } from '../../core/models';

@Component({ selector: 'app-announcements', standalone: false, templateUrl: './announcements.html', styleUrl: './announcements.scss' })
export class AnnouncementsComponent implements OnInit {
  announcements: Announcement[] = []; 
  loading = true; 
  isMod = false;
  showModal = false; 
  form = { title: '', content: '' };

  constructor(
    private annSvc: AnnouncementService, 
    private auth: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.isMod = this.auth.isModerator();
    this.load();
  }

  load() { 
    this.loading = true;
    this.annSvc.getAll().subscribe({ 
      next: a => { 
        this.announcements = a; 
        this.loading = false;
        this.cdr.detectChanges();
      }, 
      error: () => { this.loading = false; this.cdr.detectChanges(); }
    }); 
  }

  openModal() { this.showModal = true; this.cdr.detectChanges(); }
  
  closeModal() { 
    this.showModal = false; 
    this.form = { title: '', content: '' };
    this.cdr.detectChanges();
  }

  submit() {
    if (!this.form.title) return;
    this.annSvc.create(this.form).subscribe({ 
      next: () => { this.closeModal(); this.load(); },
      error: () => this.cdr.detectChanges()
    });
  }

  delete(id: number) {
    if (confirm('Delete this announcement?')) {
      this.annSvc.delete(id).subscribe(() => this.load());
    }
  }
}
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/services/auth';
import { PublicationService } from '../../core/services/publication';
import { ResearcherService } from '../../core/services/researcher';
import { DomainService } from '../../core/services/domain';
import { AnnouncementService } from '../../core/services/announcement';
import { Publication, Researcher, Domain, Announcement } from '../../core/models';

@Component({ selector: 'app-dashboard', standalone: false, templateUrl: './dashboard.html', styleUrl: './dashboard.scss' })
export class DashboardComponent implements OnInit {
  publications: Publication[] = [];
  researchers: Researcher[] = [];
  domains: Domain[] = [];
  announcements: Announcement[] = [];
  loading = true;
  aiQuery = '';
  username = '';

  get recentPublications() { return this.publications.slice(0, 4); }
  get recentAnnouncements() { return this.announcements.slice(0, 5); }

  constructor(
    private pubSvc: PublicationService, private resSvc: ResearcherService,
    private domSvc: DomainService, private annSvc: AnnouncementService,
    private auth: AuthService, private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.username = this.auth.currentUser?.username || '';
    forkJoin([this.pubSvc.getAll(), this.resSvc.getAll(), this.domSvc.getAll(), this.annSvc.getAll()])
      .subscribe({ 
        next: ([p, r, d, a]) => { 
          this.publications = p; 
          this.researchers = r; 
          this.domains = d; 
          this.announcements = a; 
          this.loading = false;
          this.cdr.detectChanges();
        }, 
        error: () => { this.loading = false; this.cdr.detectChanges(); }
      });
  }

  goAiSearch() {
    if (this.aiQuery.trim()) this.router.navigate(['/publications'], { queryParams: { ai: this.aiQuery } });
  }
}
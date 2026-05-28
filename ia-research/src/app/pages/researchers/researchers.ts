import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router } from '@angular/router';
import { ResearcherService } from '../../core/services/researcher';
import { DomainService } from '../../core/services/domain';
import { Researcher, Domain } from '../../core/models';

@Component({ selector: 'app-researchers', standalone: false, templateUrl: './researchers.html', styleUrl: './researchers.scss' })
export class ResearchersComponent implements OnInit {
  researchers: Researcher[] = []; filtered: Researcher[] = []; domains: Domain[] = [];
  searchQuery = ''; selectedDomain = ''; loading = true;

  constructor(
    private resSvc: ResearcherService, 
    private domSvc: DomainService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.domSvc.getAll().subscribe(d => { this.domains = d; this.cdr.detectChanges(); });
    this.resSvc.getAll().subscribe({ 
      next: r => { 
        this.researchers = r; 
        this.filtered = r; 
        this.loading = false;
        this.cdr.detectChanges();
      }, 
      error: () => { this.loading = false; this.cdr.detectChanges(); }
    });
  }

  onSearch() {
    const q = this.searchQuery.toLowerCase();
    this.filtered = this.researchers.filter(r => `${r.firstName} ${r.lastName}`.toLowerCase().includes(q));
    this.cdr.detectChanges();
  }

  onDomainFilter() {
    if (this.selectedDomain) {
      this.resSvc.getByDomain(+this.selectedDomain).subscribe(r => { this.filtered = r; this.cdr.detectChanges(); });
    } else { 
      this.filtered = this.researchers; 
      this.cdr.detectChanges(); 
    }
  }

  goToDetail(id: number) { this.router.navigate(['/researchers', id]); }
}
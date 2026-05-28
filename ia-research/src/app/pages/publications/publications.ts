import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PublicationService } from '../../core/services/publication';
import { DomainService } from '../../core/services/domain';
import { Publication, Domain } from '../../core/models';
import { AiService } from '../../core/services/ai.service';

@Component({ selector: 'app-publications', standalone: false, templateUrl: './publications.html', styleUrl: './publications.scss' })
export class PublicationsComponent implements OnInit {
  publications: Publication[] = [];
  filtered: Publication[] = [];
  domains: Domain[] = [];
  searchQuery = ''; selectedDomain = '';
  loading = true; aiMode = false; aiLoading = false; aiSummary = '';

  constructor(
    private pubSvc: PublicationService, 
    private domSvc: DomainService, 
    private route: ActivatedRoute,
    private router: Router,
    private aiSvc: AiService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    this.domSvc.getAll().subscribe(d => { this.domains = d; this.cdr.detectChanges(); });
    this.route.queryParams.subscribe(params => {
      if (params['ai']) { this.aiMode = true; this.handleAiSearch(params['ai']); }
    });
    this.pubSvc.getAll().subscribe({ 
      next: p => { 
        this.publications = p; 
        this.filtered = p; 
        this.loading = false;
        this.cdr.detectChanges();
      }, 
      error: (e) => { 
        console.error('Error:', e);
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onSearch() {
    const q = this.searchQuery.toLowerCase();
    this.filtered = this.publications.filter(p =>
      p.title.toLowerCase().includes(q) || (p.abstract_ || '').toLowerCase().includes(q)
    );
    if (this.selectedDomain) this.filtered = this.filtered.filter(p => p.domain?.id == +this.selectedDomain);
    this.cdr.detectChanges();
  }

  onDomainFilter() {
    if (this.selectedDomain) {
      this.pubSvc.getByDomain(+this.selectedDomain).subscribe(p => { this.filtered = p; this.cdr.detectChanges(); });
    } else { this.filtered = this.publications; this.cdr.detectChanges(); }
  }

handleAiSearch(query: string) {
  this.aiLoading = true;
  this.searchQuery = query;
  this.aiSvc.semanticSearch(query).subscribe({
    next: results => {
      this.filtered = results;
      this.aiSummary = `Found ${results.length} result(s) for "${query}"`;
      this.aiLoading = false;
      this.loading = false;
      this.cdr.detectChanges();
    },
    error: () => {
      // Fallback to keyword search
      this.pubSvc.search(query).subscribe({
        next: results => {
          this.filtered = results;
          this.aiSummary = `Found ${results.length} result(s) for "${query}"`;
          this.aiLoading = false;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: () => { this.aiLoading = false; this.loading = false; this.cdr.detectChanges(); }
      });
    }
  });
}
  downloadFile(filePath: string) {
  this.pubSvc.downloadFile(filePath);
}
  goToDetail(id: number) { this.router.navigate(['/publications', id]); }
  clearAi() { this.aiMode = false; this.aiSummary = ''; this.searchQuery = ''; this.filtered = this.publications; this.cdr.detectChanges(); }
}
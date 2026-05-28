import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ResearcherService } from '../../core/services/researcher';
import { PublicationService } from '../../core/services/publication';
import { Researcher, Publication } from '../../core/models';

@Component({ selector: 'app-researcher-detail', standalone: false, templateUrl: './researcher-detail.html', styleUrl: './researcher-detail.scss' })
export class ResearcherDetailComponent implements OnInit {
  researcher?: Researcher; 
  publications: Publication[] = []; 
  loading = true;

  constructor(
    private route: ActivatedRoute, 
    private resSvc: ResearcherService, 
    private pubSvc: PublicationService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    const id = +this.route.snapshot.paramMap.get('id')!;
    this.resSvc.getById(id).subscribe({ 
      next: r => {
        this.researcher = r;
        this.cdr.detectChanges();
        this.pubSvc.getByResearcher(id).subscribe({ 
          next: p => { 
            this.publications = p; 
            this.loading = false;
            this.cdr.detectChanges();
          }, 
          error: () => { this.loading = false; this.cdr.detectChanges(); }
        });
      }, 
      error: () => { this.loading = false; this.cdr.detectChanges(); }
    });
  }
}
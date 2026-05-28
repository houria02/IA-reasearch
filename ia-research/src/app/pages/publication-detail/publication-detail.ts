import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PublicationService } from '../../core/services/publication';
import { AiService } from '../../core/services/ai.service';
import { Publication } from '../../core/models';

@Component({ selector: 'app-publication-detail', standalone: false, templateUrl: './publication-detail.html', styleUrl: './publication-detail.scss' })
export class PublicationDetailComponent implements OnInit {
  pub?: Publication;
  loading = true;
  aiSummary = '';
  aiLoading = false;

  constructor(
    private route: ActivatedRoute,
    private pubSvc: PublicationService,
    private aiSvc: AiService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) { this.loading = false; return; }
    this.pubSvc.getById(+id).subscribe({
      next: p => { this.pub = p; this.loading = false; this.cdr.detectChanges(); },
      error: () => { this.loading = false; this.cdr.detectChanges(); }
    });
  }

  generateSummary() {
    if (!this.pub?.id) return;
    this.aiLoading = true;
    this.cdr.detectChanges();
    this.aiSvc.summarize(this.pub.id).subscribe({
      next: res => { this.aiSummary = res.summary; this.aiLoading = false; this.cdr.detectChanges(); },
      error: () => { this.aiSummary = 'AI service unavailable.'; this.aiLoading = false; this.cdr.detectChanges(); }
    });
  }

  downloadFile() {
    if (this.pub?.filePath) this.pubSvc.downloadFile(this.pub.filePath);
  }
}
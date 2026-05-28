import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { PublicationService } from '../../core/services/publication';
import { ResearcherService } from '../../core/services/researcher';
import { DomainService } from '../../core/services/domain';
import { AuthService } from '../../core/services/auth';
import { UserRole, Publication, Researcher, Domain, User } from '../../core/models';
import { HttpClient } from '@angular/common/http';

@Component({ selector: 'app-admin', standalone: false, templateUrl: './admin.html', styleUrl: './admin.scss' })
export class AdminComponent implements OnInit {
  tabs = [
    { key: 'publications', label: 'Publications' },
    { key: 'researchers', label: 'Researchers' },
    { key: 'domains', label: 'Domains' },
    { key: 'users', label: 'Users' }
  ];
  activeTab = 'publications';
  publications: Publication[] = [];
  researchers: Researcher[] = [];
  domains: Domain[] = [];
  users: User[] = [];
  showModal = false;
  modalType = '';
  pubForm: any = {
    title: '', abstract_: '', doi: '',
    publicationDate: '', domainId: '',
    sourceType: 'url', fileUrl: ''
  };
  resForm: any = { firstName: '', lastName: '', email: '', bio: '', domainId: '' };
  domainName = '';
  selectedFile: File | null = null;
  uploadLoading = false;
  extractLoading = false;
  extractResult: any = null;

  constructor(
    private pubSvc: PublicationService,
    private resSvc: ResearcherService,
    private domSvc: DomainService,
    private auth: AuthService,
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit() { this.loadAll(); }

  loadAll() {
    this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
    this.resSvc.getAll().subscribe(r => { this.researchers = r; this.cdr.detectChanges(); });
    this.domSvc.getAll().subscribe(d => { this.domains = d; this.cdr.detectChanges(); });
    this.http.get<User[]>('http://localhost:8081/api/users').subscribe(u => { this.users = u; this.cdr.detectChanges(); });
  }

  openModal(type: string) { this.modalType = type; this.showModal = true; this.cdr.detectChanges(); }

  closeModal() {
    this.showModal = false;
    this.selectedFile = null;
    this.uploadLoading = false;
    this.pubForm = { title: '', abstract_: '', doi: '', publicationDate: '', domainId: '', sourceType: 'url', fileUrl: '' };
    this.resForm = { firstName: '', lastName: '', email: '', bio: '', domainId: '' };
    this.domainName = '';
    this.cdr.detectChanges();
  }

  onFileSelect(event: any) {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') { this.selectedFile = file; this.cdr.detectChanges(); }
  }

  onFileDrop(event: DragEvent) {
    event.preventDefault();
    const file = event.dataTransfer?.files[0];
    if (file && file.type === 'application/pdf') { this.selectedFile = file; this.cdr.detectChanges(); }
  }

  submitPublication() {
    this.uploadLoading = true;
    this.cdr.detectChanges();

    const payload: any = {
      title: this.pubForm.title,
      abstract_: this.pubForm.abstract_,
      doi: this.pubForm.doi,
      publicationDate: this.pubForm.publicationDate
    };
    if (this.pubForm.domainId) payload.domain = { id: +this.pubForm.domainId };
    if (this.pubForm.sourceType === 'url' && this.pubForm.fileUrl) {
      payload.filePath = this.pubForm.fileUrl;
    }

    this.pubSvc.create(payload).subscribe({
      next: (created) => {
        if (this.pubForm.sourceType === 'file' && this.selectedFile && created.id) {
          this.pubSvc.uploadFile(created.id, this.selectedFile).subscribe({
            next: () => {
              this.uploadLoading = false;
              this.closeModal();
              this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
            },
            error: () => {
              this.uploadLoading = false;
              this.closeModal();
              this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
            }
          });
        } else {
          this.uploadLoading = false;
          this.closeModal();
          this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
        }
      },
      error: (e) => { console.error('Create error:', e); this.uploadLoading = false; this.cdr.detectChanges(); }
    });
  }

  submitResearcher() {
    const payload: any = { ...this.resForm };
    if (this.resForm.domainId) payload.domain = { id: +this.resForm.domainId };
    delete payload.domainId;
    this.resSvc.create(payload).subscribe(() => {
      this.closeModal();
      this.resSvc.getAll().subscribe(r => { this.researchers = r; this.cdr.detectChanges(); });
    });
  }

  submitDomain() {
    this.domSvc.create({ name: this.domainName }).subscribe(() => {
      this.closeModal();
      this.domSvc.getAll().subscribe(d => { this.domains = d; this.cdr.detectChanges(); });
    });
  }

  deletePublication(id: number) {
    if (confirm('Delete this publication?')) {
      this.pubSvc.delete(id).subscribe(() => {
        this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
      });
    }
  }

  deleteResearcher(id: number) {
    if (confirm('Delete this researcher?')) {
      this.resSvc.delete(id).subscribe(() => {
        this.resSvc.getAll().subscribe(r => { this.researchers = r; this.cdr.detectChanges(); });
      });
    }
  }

  deleteDomain(id: number) {
    if (confirm('Delete this domain?')) {
      this.domSvc.delete(id).subscribe(() => {
        this.domSvc.getAll().subscribe(d => { this.domains = d; this.cdr.detectChanges(); });
      });
    }
  }

  updateRole(id: number, role: UserRole) {
    this.http.put<User>(`http://localhost:8081/api/users/${id}/role?role=${role}`, {})
      .subscribe(() => this.cdr.detectChanges());
  }

  extractAllContent() {
    this.extractLoading = true;
    this.extractResult = null;
    this.cdr.detectChanges();
    this.http.post<any>('http://localhost:8081/api/publications/extract-all', {})
      .subscribe({
        next: result => {
          this.extractResult = result;
          this.extractLoading = false;
          console.log('Extraction result:', result);
          this.pubSvc.getAll().subscribe(p => { this.publications = p; this.cdr.detectChanges(); });
        },
        error: (e) => {
          console.error('Extraction failed:', e);
          this.extractLoading = false;
          this.cdr.detectChanges();
        }
      });
  }

  roleBadge(role: UserRole) {
    return role === 'ADMIN' ? 'admin' : role === 'MODERATOR' ? 'mod' : 'user';
  }
}
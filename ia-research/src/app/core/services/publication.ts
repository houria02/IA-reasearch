import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Publication } from '../models';

@Injectable({ providedIn: 'root' })
export class PublicationService {
  private readonly API = 'http://localhost:8081/api/publications';
  constructor(private http: HttpClient) {}

  getAll(): Observable<Publication[]> { return this.http.get<Publication[]>(this.API); }
  getById(id: number): Observable<Publication> { return this.http.get<Publication>(`${this.API}/${id}`); }
  search(keyword: string): Observable<Publication[]> { return this.http.get<Publication[]>(`${this.API}/search?keyword=${keyword}`); }
  getByDomain(domainId: number): Observable<Publication[]> { return this.http.get<Publication[]>(`${this.API}/domain/${domainId}`); }
  getByResearcher(researcherId: number): Observable<Publication[]> { return this.http.get<Publication[]>(`${this.API}/researcher/${researcherId}`); }
  create(p: Partial<Publication>): Observable<Publication> { return this.http.post<Publication>(this.API, p); }
  update(id: number, p: Partial<Publication>): Observable<Publication> { return this.http.put<Publication>(`${this.API}/${id}`, p); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.API}/${id}`); }
  uploadFile(id: number, file: File): Observable<string> {
  const fd = new FormData();
  fd.append('file', file);
  return this.http.post(`${this.API}/${id}/upload`, fd, { responseType: 'text' });
}
downloadFile(filePath: string): void {
  if (filePath.startsWith('http://') || filePath.startsWith('https://')) {
    // URL externe (arXiv) → ouvrir dans nouvel onglet
    window.open(filePath, '_blank');
  } else {
    // Fichier local → ton code existant intact
    this.http.get(`http://localhost:8081/uploads/${filePath}`, {
      responseType: 'blob'
    }).subscribe(blob => {
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = filePath.substring(filePath.indexOf('_') + 1);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      setTimeout(() => window.URL.revokeObjectURL(url), 100);
    });
  }
}
}

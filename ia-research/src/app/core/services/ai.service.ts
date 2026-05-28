import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Publication } from '../models';

@Injectable({ providedIn: 'root' })
export class AiService {
  private readonly API = 'http://localhost:8081/api/ai';
  constructor(private http: HttpClient) {}

  summarize(id: number): Observable<{ summary: string }> {
    return this.http.post<{ summary: string }>(`${this.API}/summarize/${id}`, {});
  }

  semanticSearch(query: string): Observable<Publication[]> {
    return this.http.get<Publication[]>(`${this.API}/search?query=${encodeURIComponent(query)}`);
  }
}
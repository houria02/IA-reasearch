import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Researcher } from '../models';

@Injectable({ providedIn: 'root' })
export class ResearcherService {
  private readonly API = 'http://localhost:8081/api/researchers';
  constructor(private http: HttpClient) {}

  getAll(): Observable<Researcher[]> { return this.http.get<Researcher[]>(this.API); }
  getById(id: number): Observable<Researcher> { return this.http.get<Researcher>(`${this.API}/${id}`); }
  search(name: string): Observable<Researcher[]> { return this.http.get<Researcher[]>(`${this.API}/search?name=${name}`); }
  getByDomain(domainId: number): Observable<Researcher[]> { return this.http.get<Researcher[]>(`${this.API}/domain/${domainId}`); }
  create(r: Partial<Researcher>): Observable<Researcher> { return this.http.post<Researcher>(this.API, r); }
  update(id: number, r: Partial<Researcher>): Observable<Researcher> { return this.http.put<Researcher>(`${this.API}/${id}`, r); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.API}/${id}`); }
}

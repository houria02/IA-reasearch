import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Domain } from '../models';

@Injectable({ providedIn: 'root' })
export class DomainService {
  private readonly API = 'http://localhost:8081/api/domains';
  constructor(private http: HttpClient) {}

  getAll(): Observable<Domain[]> { return this.http.get<Domain[]>(this.API); }
  getById(id: number): Observable<Domain> { return this.http.get<Domain>(`${this.API}/${id}`); }
  create(d: Partial<Domain>): Observable<Domain> { return this.http.post<Domain>(this.API, d); }
  update(id: number, d: Partial<Domain>): Observable<Domain> { return this.http.put<Domain>(`${this.API}/${id}`, d); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.API}/${id}`); }
}

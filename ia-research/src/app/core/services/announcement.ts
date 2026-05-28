import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Announcement } from '../models';

@Injectable({ providedIn: 'root' })
export class AnnouncementService {
  private readonly API = 'http://localhost:8081/api/announcements';
  constructor(private http: HttpClient) {}

  getAll(): Observable<Announcement[]> { return this.http.get<Announcement[]>(this.API); }
  getById(id: number): Observable<Announcement> { return this.http.get<Announcement>(`${this.API}/${id}`); }
  create(a: Partial<Announcement>): Observable<Announcement> { return this.http.post<Announcement>(this.API, a); }
  update(id: number, a: Partial<Announcement>): Observable<Announcement> { return this.http.put<Announcement>(`${this.API}/${id}`, a); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.API}/${id}`); }
}

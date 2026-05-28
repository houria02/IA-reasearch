import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';
import { LoginComponent } from './pages/login/login';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { PublicationsComponent } from './pages/publications/publications';
import { PublicationDetailComponent } from './pages/publication-detail/publication-detail';
import { ResearchersComponent } from './pages/researchers/researchers';
import { ResearcherDetailComponent } from './pages/researcher-detail/researcher-detail';
import { AnnouncementsComponent } from './pages/announcements/announcements';
import { AdminComponent } from './pages/admin/admin';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'publications', component: PublicationsComponent, canActivate: [authGuard] },
  { path: 'publications/:id', component: PublicationDetailComponent, canActivate: [authGuard] },
  { path: 'researchers', component: ResearchersComponent, canActivate: [authGuard] },
  { path: 'researchers/:id', component: ResearcherDetailComponent, canActivate: [authGuard] },
  { path: 'announcements', component: AnnouncementsComponent, canActivate: [authGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [authGuard] },
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: '**', redirectTo: '/dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}

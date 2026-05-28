import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import {
  HttpClientModule,
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AppRoutingModule } from './app-routing-module';
import { AppComponent } from './app';
import { jwtInterceptor } from './core/interceptors/jwt-interceptor';

import { LoginComponent } from './pages/login/login';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { PublicationsComponent } from './pages/publications/publications';
import { PublicationDetailComponent } from './pages/publication-detail/publication-detail';
import { ResearchersComponent } from './pages/researchers/researchers';
import { ResearcherDetailComponent } from './pages/researcher-detail/researcher-detail';
import { AnnouncementsComponent } from './pages/announcements/announcements';
import { AdminComponent } from './pages/admin/admin';
import { NavbarComponent } from './shared/components/navbar/navbar';
import { SidebarComponent } from './shared/components/sidebar/sidebar';
import { RouterModule } from '@angular/router';
import { ChatbotComponent } from './shared/components/chatbot/chatbot';

@NgModule({
  declarations: [
  AppComponent, LoginComponent, DashboardComponent,
  PublicationsComponent, PublicationDetailComponent,
  ResearchersComponent, ResearcherDetailComponent,
  AnnouncementsComponent, AdminComponent,
  NavbarComponent, SidebarComponent,
  ChatbotComponent 
],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    AppRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
  ],
  providers: [provideHttpClient(withInterceptors([jwtInterceptor]))],
  bootstrap: [AppComponent],
})
export class AppModule {}

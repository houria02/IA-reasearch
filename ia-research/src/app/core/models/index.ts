export interface Domain {
  id: number;
  name: string;
}

export interface Researcher {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  bio: string;
  domain: Domain;
}

export interface Publication {
  id: number;
  title: string;
  abstract_: string | null;
  publicationDate: string | null;
  doi: string | null;
  content: string | null;
  filePath: string | null;
  domain: Domain | null;
  researchers: Researcher[];
}

export interface Announcement {
  id: number;
  title: string;
  content: string;
  createdAt: string;
  user?: { id: number; username: string };
}

export type UserRole = 'ADMIN' | 'MODERATOR' | 'USER';

export interface User {
  id: number;
  username: string;
  email: string;
  role: UserRole;
}

export interface AuthResponse {
  token: string;
  username: string;
  role: UserRole;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

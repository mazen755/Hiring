import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { API_URL } from '../tokens/api-url.token';
import { AuthResponse, LoginRequest, RegisterRequest } from '../models/auth.model';
import { User } from '../models/user.model';
import { StorageService } from './storage.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = inject(API_URL);
  private readonly storage = inject(StorageService);

  private readonly _user = signal<User | null>(this.storage.user);
  private readonly _token = signal<string | null>(this.storage.token);

  readonly currentUser = this._user.asReadonly();
  readonly token = this._token.asReadonly();
  readonly isLoggedIn = computed(() => this._token() !== null);
  readonly role = computed(() => this._user()?.role ?? null);

  login(request: LoginRequest): Observable<User> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/auth/login`, request)
      .pipe(map((response) => this.applySession(response)));
  }

  register(request: RegisterRequest): Observable<User> {
    return this.http
      .post<AuthResponse>(`${this.apiUrl}/auth/register`, request)
      .pipe(map((response) => this.applySession(response)));
  }

  logout(): void {
    this.storage.clear();
    this._user.set(null);
    this._token.set(null);
  }

  private applySession(response: AuthResponse): User {
    const user: User = {
      id: response.user.id,
      fullName: response.user.fullName,
      email: response.user.email,
      role: response.user.role,
    };
    this.storage.saveSession(response.token, user);
    this._user.set(user);
    this._token.set(response.token);
    return user;
  }
}

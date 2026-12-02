import { Injectable } from '@angular/core';
import { User } from '../models/user.model';

const TOKEN_KEY = 'hms_token';
const USER_KEY = 'hms_user';

@Injectable({ providedIn: 'root' })
export class StorageService {
  get token(): string | null {
    return this.read(TOKEN_KEY);
  }

  get user(): User | null {
    const raw = this.read(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }

  saveSession(token: string, user: User): void {
    this.write(TOKEN_KEY, token);
    this.write(USER_KEY, JSON.stringify(user));
  }

  clear(): void {
    this.remove(TOKEN_KEY);
    this.remove(USER_KEY);
  }

  private read(key: string): string | null {
    try {
      return localStorage.getItem(key);
    } catch {
      return null;
    }
  }

  private write(key: string, value: string): void {
    try {
      localStorage.setItem(key, value);
    } catch {
      /* storage unavailable */
    }
  }

  private remove(key: string): void {
    try {
      localStorage.removeItem(key);
    } catch {
      /* storage unavailable */
    }
  }
}

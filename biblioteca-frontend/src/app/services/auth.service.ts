import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface AuthResponse {
  token: string;
  tipo: string;
  username: string;
  rol: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/auth';
  private tokenKey = 'jwt_token';
  private rolKey = 'user_rol';

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, { username, password }).pipe(
      tap((res) => {
        localStorage.setItem(this.tokenKey, res.token);
        if (res.rol) {
          localStorage.setItem(this.rolKey, res.rol.toUpperCase());
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.rolKey);
  }

  obtenerToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  obtenerRol(): string | null {
    return localStorage.getItem(this.rolKey);
  }

  esAdmin(): boolean {
    const rol = this.obtenerRol();
    return rol === 'ADMIN' || rol === 'ROLE_ADMIN';
  }

  estaAutenticado(): boolean {
    return !!this.obtenerToken();
  }
}
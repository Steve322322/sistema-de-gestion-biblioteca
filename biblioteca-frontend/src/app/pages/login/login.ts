import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private authService = inject(AuthService);
  private router = inject(Router);

  username = '';
  password = '';
  error = '';
  cargando = false;

  iniciarSesion(): void {
    this.error = '';

    if (!this.username.trim() || !this.password.trim()) {
      this.error = 'Por favor, ingresa tu usuario y contraseña.';
      return;
    }

    this.cargando = true;
    this.authService.login(this.username.trim(), this.password).subscribe({
      next: () => {
        this.cargando = false;
        this.router.navigate(['/home']);
      },
      error: (err) => {
        this.cargando = false;
        if (err.status === 401 || err.status === 403) {
          this.error = 'Usuario o contraseña incorrectos.';
        } else {
          this.error = 'No se pudo conectar con el servidor (revisa que Spring Boot esté encendido en el puerto 8080).';
        }
      }
    });
  }
}
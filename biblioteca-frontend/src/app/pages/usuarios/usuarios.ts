import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Usuario, UsuarioService } from '../../services/usuario.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.css'
})
export class Usuarios implements OnInit {
  private usuarioService = inject(UsuarioService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  usuarios: Usuario[] = [];
  nuevoUsuario: Usuario = {
    username: '',
    password: '',
    rol: 'ASISTENTE'
  };

  rolesDisponibles = ['ADMIN', 'ASISTENTE', 'CLIENTE'];
  mensaje = '';
  error = '';

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.error = '';
    this.usuarioService.listar().subscribe({
      next: (data) => {
        this.usuarios = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        if (err.status === 403) {
          this.error = 'Acceso denegado: solo el rol ADMIN puede gestionar usuarios.';
        } else if (err.status === 401) {
          this.error = 'Sesión expirada. Vuelve a iniciar sesión.';
        } else {
          this.error = 'No se pudieron cargar los usuarios desde el servidor.';
        }
        this.cdr.detectChanges();
      }
    });
  }

  guardar(): void {
    this.mensaje = '';
    this.error = '';

    if (!this.nuevoUsuario.username.trim() || !this.nuevoUsuario.password?.trim()) {
      this.error = 'El usuario y la contraseña son obligatorios.';
      return;
    }

    const payload: Usuario = {
      username: this.nuevoUsuario.username.trim(),
      password: this.nuevoUsuario.password.trim(),
      rol: this.nuevoUsuario.rol
    };

    this.usuarioService.crear(payload).subscribe({
      next: () => {
        this.mensaje = 'Usuario registrado correctamente.';
        this.limpiarFormulario();
        this.cargarUsuarios();
      },
      error: (err) => {
        if (err.status === 403) {
          this.error = 'No tienes permisos para crear usuarios (requiere rol ADMIN).';
        } else {
          this.error = err.error?.error || 'No se pudo registrar el usuario.';
        }
        this.cdr.detectChanges();
      }
    });
  }

  limpiarFormulario(): void {
    this.nuevoUsuario = {
      username: '',
      password: '',
      rol: 'ASISTENTE'
    };
  }

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
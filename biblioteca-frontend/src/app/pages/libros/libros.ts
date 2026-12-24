import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Libro, LibroService } from '../../services/libro.service';
import { Categoria, CategoriaService } from '../../services/categoria.service';
import { AuthService } from '../../services/auth.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-libros',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './libros.html',
  styleUrl: './libros.css'
})
export class Libros implements OnInit {
  private libroService = inject(LibroService);
  private categoriaService = inject(CategoriaService);
  public authService = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private noti = inject(NotificacionService);

  libros: Libro[] = [];
  categorias: Categoria[] = [];

  libroActual = {
    titulo: '',
    autor: '',
    precio: 0,
    stock: 0,
    imagenUrl: '',
    categoriaId: 0
  };

  editandoId: number | null = null;
  mensaje = '';
  error = '';

  ngOnInit(): void {
    this.cargarCategorias();
    this.cargarLibros();
  }

  cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (data) => {
        this.categorias = data;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'No se pudieron cargar las categorías.';
        this.noti.error('Error de carga', this.error);
        this.cdr.detectChanges();
      }
    });
  }

  cargarLibros(): void {
    this.error = '';
    this.libroService.listar().subscribe({
      next: (data) => {
        this.libros = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        if (err.status === 401 || err.status === 403) {
          this.error = 'No autorizado o sesión expirada. Vuelve a iniciar sesión.';
          this.noti.error('Sesión expirada', this.error);
        } else {
          this.error = 'No se pudieron cargar los libros desde el servidor.';
          this.noti.error('Error de carga', this.error);
        }
        this.cdr.detectChanges();
      }
    });
  }

  guardar(): void {
    this.mensaje = '';
    this.error = '';

    if (!this.libroActual.titulo.trim() || !this.libroActual.autor.trim()) {
      this.error = 'El título y el autor son obligatorios.';
      this.noti.error('Campos requeridos', this.error);
      return;
    }

    if (this.libroActual.precio < 0 || this.libroActual.stock < 0) {
      this.error = 'El precio y el stock no pueden ser negativos.';
      this.noti.error('Valores inválidos', this.error);
      return;
    }

    if (!this.libroActual.categoriaId) {
      this.error = 'Debes seleccionar una categoría.';
      this.noti.error('Categoría requerida', this.error);
      return;
    }

    const payload: Libro = {
      titulo: this.libroActual.titulo.trim(),
      autor: this.libroActual.autor.trim(),
      precio: Number(this.libroActual.precio),
      stock: Number(this.libroActual.stock),
      imagenUrl: this.libroActual.imagenUrl.trim(),
      categoriaLibro: {
        id: Number(this.libroActual.categoriaId),
        nombre: ''
      }
    };

    if (this.editandoId !== null) {
      this.libroService.actualizar(this.editandoId, payload).subscribe({
        next: () => {
          this.mensaje = 'Libro actualizado correctamente.';
          this.noti.exito(this.mensaje);
          this.limpiarFormulario();
          this.cargarLibros();
        },
        error: (err) => {
          this.error = err.error?.error || 'No se pudo actualizar el libro.';
          this.noti.error('Error al actualizar', this.error);
          this.cdr.detectChanges();
        }
      });
    } else {
      this.libroService.crear(payload).subscribe({
        next: () => {
          this.mensaje = 'Libro registrado correctamente.';
          this.noti.exito(this.mensaje);
          this.limpiarFormulario();
          this.cargarLibros();
        },
        error: (err) => {
          this.error = err.error?.error || 'No se pudo registrar el libro.';
          this.noti.error('Error al registrar', this.error);
          this.cdr.detectChanges();
        }
      });
    }
  }

  editar(libro: Libro): void {
    this.editandoId = libro.id ?? null;
    this.libroActual = {
      titulo: libro.titulo,
      autor: libro.autor,
      precio: libro.precio,
      stock: libro.stock,
      imagenUrl: libro.imagenUrl ?? '',
      categoriaId: libro.categoriaLibro?.id ?? 0
    };
    this.mensaje = '';
    this.error = '';
  }

  async eliminar(id?: number): Promise<void> {
    if (!id) return;

    const confirmado = await this.noti.confirmar(
      '¿Eliminar libro?',
      'Esta acción no se puede deshacer.',
      'Sí, eliminar'
    );
    if (!confirmado) return;

    this.mensaje = '';
    this.error = '';
    this.libroService.eliminar(id).subscribe({
      next: () => {
        this.mensaje = 'Libro eliminado correctamente.';
        this.noti.exito(this.mensaje);
        this.cargarLibros();
      },
      error: (err) => {
        this.error = err.error?.error || 'No se pudo eliminar el libro.';
        this.noti.error('No se pudo eliminar', this.error);
        this.cdr.detectChanges();
      }
    });
  }

  limpiarFormulario(): void {
    this.editandoId = null;
    this.libroActual = {
      titulo: '',
      autor: '',
      precio: 0,
      stock: 0,
      imagenUrl: '',
      categoriaId: 0
    };
  }

  async cerrarSesion(): Promise<void> {
    const confirmado = await this.noti.confirmar(
      '¿Cerrar sesión?',
      'Tendrás que volver a ingresar tus credenciales para entrar.',
      'Sí, salir'
    );
    if (!confirmado) return;

    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
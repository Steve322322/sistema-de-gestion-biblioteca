import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Categoria, CategoriaService } from '../../services/categoria.service';
import { AuthService } from '../../services/auth.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-categorias',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './categorias.html',
  styleUrl: './categorias.css'
})
export class Categorias implements OnInit {
  private categoriaService = inject(CategoriaService);
  public authService = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private noti = inject(NotificacionService);

  categorias: Categoria[] = [];
  categoriaActual: Categoria = { nombre: '', descripcion: '' };
  editandoId: number | null = null;
  mensaje = '';
  error = '';

  ngOnInit(): void {
    this.cargarCategorias();
  }

  cargarCategorias(): void {
    this.error = '';
    this.categoriaService.listar().subscribe({
      next: (data) => {
        this.categorias = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        if (err.status === 401 || err.status === 403) {
          this.error = 'No autorizado o sesión expirada. Vuelve a iniciar sesión.';
          this.noti.error('Sesión expirada', this.error);
        } else {
          this.error = 'No se pudieron cargar las categorías desde el servidor.';
          this.noti.error('Error de carga', this.error);
        }
        this.cdr.detectChanges();
      }
    });
  }

  guardar(): void {
    this.mensaje = '';
    this.error = '';

    if (!this.categoriaActual.nombre.trim()) {
      this.error = 'El nombre de la categoría es obligatorio.';
      this.noti.error('Campo requerido', this.error);
      return;
    }

    if (this.editandoId !== null) {
      this.categoriaService.actualizar(this.editandoId, this.categoriaActual).subscribe({
        next: () => {
          this.mensaje = 'Categoría actualizada correctamente.';
          this.noti.exito(this.mensaje);
          this.limpiarFormulario();
          this.cargarCategorias();
        },
        error: () => {
          this.error = 'No se pudo actualizar la categoría.';
          this.noti.error('Error al actualizar', this.error);
          this.cdr.detectChanges();
        }
      });
    } else {
      this.categoriaService.crear(this.categoriaActual).subscribe({
        next: () => {
          this.mensaje = 'Categoría registrada correctamente.';
          this.noti.exito(this.mensaje);
          this.limpiarFormulario();
          this.cargarCategorias();
        },
        error: () => {
          this.error = 'No se pudo registrar la categoría.';
          this.noti.error('Error al registrar', this.error);
          this.cdr.detectChanges();
        }
      });
    }
  }

  editar(cat: Categoria): void {
    this.editandoId = cat.id ?? null;
    this.categoriaActual = {
      nombre: cat.nombre,
      descripcion: cat.descripcion ?? ''
    };
    this.mensaje = '';
    this.error = '';
  }

  async eliminar(id?: number): Promise<void> {
    if (!id) return;

    const confirmado = await this.noti.confirmar(
      '¿Eliminar categoría?',
      'Esta acción no se puede deshacer.',
      'Sí, eliminar'
    );
    if (!confirmado) return;

    this.mensaje = '';
    this.error = '';
    this.categoriaService.eliminar(id).subscribe({
      next: () => {
        this.mensaje = 'Categoría eliminada correctamente.';
        this.noti.exito(this.mensaje);
        this.cargarCategorias();
      },
      error: () => {
        this.error = 'No se pudo eliminar la categoría (verifica que no tenga libros asociados).';
        this.noti.error('No se pudo eliminar', this.error);
        this.cdr.detectChanges();
      }
    });
  }

  limpiarFormulario(): void {
    this.editandoId = null;
    this.categoriaActual = { nombre: '', descripcion: '' };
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
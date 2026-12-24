import { Injectable } from '@angular/core';
import Swal from 'sweetalert2';

@Injectable({
  providedIn: 'root'
})
export class NotificacionService {

  // Confirmación antes de eliminar o ejecutar una acción crítica
  async confirmar(titulo: string, texto: string, textoBoton = 'Sí, continuar'): Promise<boolean> {
    const resultado = await Swal.fire({
      title: titulo,
      text: texto,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#6c757d',
      confirmButtonText: textoBoton,
      cancelButtonText: 'Cancelar'
    });
    return resultado.isConfirmed;
  }

  // Notificación rápida de éxito (esquina superior derecha)
  exito(mensaje: string): void {
    Swal.fire({
      toast: true,
      position: 'top-end',
      icon: 'success',
      title: mensaje,
      showConfirmButton: false,
      timer: 2500,
      timerProgressBar: true
    });
  }

  // Alerta de error
  error(titulo: string, mensaje: string): void {
    Swal.fire({
      icon: 'error',
      title: titulo,
      text: mensaje,
      confirmButtonColor: '#0d6efd'
    });
  }
}
import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
export const authInterceptor:HttpInterceptorFn=(request,next)=>{
  const auth=inject(AuthService); const protectedApi=request.url.startsWith('/api/') && request.url!=='/api/auth/login';
  if(protectedApi && auth.session()){
    if(!auth.active()){auth.logout('Tu sesión venció. Inicia sesión nuevamente.');return throwError(()=>new Error('Tu sesión venció.'));}
    request=request.clone({setHeaders:{Authorization:'Bearer '+auth.session()!.accessToken}});
  }
  return next(request).pipe(catchError(error=>{
    if(protectedApi && error instanceof HttpErrorResponse && error.status===401)auth.logout('La sesión venció o dejó de ser válida. Inicia sesión nuevamente.');
    return throwError(()=>error);
  }));
};
export function errorMessage(e:any):string {
  // Nunca mostrar detalles técnicos arbitrarios (SQL, stack traces o mensajes del navegador).
  const messages:Record<number,string>={
    0:'No se pudo conectar con la tienda. Inténtalo nuevamente en unos momentos.',
    400:'Revisa los datos ingresados e inténtalo nuevamente.',
    401:'No se pudo validar tu acceso. Revisa tus credenciales o inicia sesión nuevamente.',
    403:'Tu cuenta no tiene permiso para realizar esta operación.',
    404:'No se encontró el registro solicitado. Comprueba el dato e inténtalo nuevamente.',
    409:'No se puede completar la operación con los datos actuales. Revisa el stock o si el registro ya existe.'
  };
  // Solo mensajes de negocio conocidos, escritos por la aplicación, pueden mostrarse literalmente.
  const safeMessages=new Set([
    'El nombre de usuario ya está registrado. Elige otro.',
    'No tienes permiso para esta operación',
    'El inventario está siendo actualizado; vuelve a intentar la operación'
  ]);
  if([400,403,404,409].includes(e?.status)&&safeMessages.has(e?.error?.mensaje))return e.error.mensaje;
  return messages[e?.status]||'No pudimos completar la operación. Inténtalo nuevamente; si continúa, contacta al administrador.';
}

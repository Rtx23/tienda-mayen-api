import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export type EmployeeRole = 'EDITOR' | 'LECTOR';
export interface Employee { id:number; username:string; rol:EmployeeRole; enabled:boolean; }
export interface EmployeeInput { username:string; password:string; rol:EmployeeRole; }

export function employeeErrors(value:EmployeeInput):string[] {
 const errors:string[]=[];
 if(!/^[a-z0-9._-]{3,60}$/.test(value.username))errors.push('Usuario: usa de 3 a 60 minúsculas, números, puntos, guiones o guiones bajos.');
 if(!value.password.trim()||value.password.length<8||new TextEncoder().encode(value.password).length>72)
  errors.push('Contraseña: mínimo 8 caracteres y máximo 72 bytes; las letras acentuadas pueden ocupar más de un byte.');
 if(!['EDITOR','LECTOR'].includes(value.rol))errors.push('Selecciona Editor o Lector.');
 return errors;
}

@Injectable({providedIn:'root'})
export class EmployeesService {
 private http=inject(HttpClient);
 list(){return firstValueFrom(this.http.get<Employee[]>('/api/admin/empleados'));}
 create(input:EmployeeInput){return firstValueFrom(this.http.post<Employee>('/api/admin/empleados',input));}
}

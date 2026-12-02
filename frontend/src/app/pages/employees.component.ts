import { Component, inject, signal, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { EmployeesService, Employee, EmployeeInput, employeeErrors } from '../core/employees.service';
import { errorMessage } from '../core/auth.interceptor';

@Component({standalone:true,imports:[FormsModule],templateUrl:'./employees.component.html'})
export class EmployeesComponent {
 @ViewChild('form') form?:NgForm;
 private service=inject(EmployeesService);
 employees=signal<Employee[]>([]);loading=signal(false);saving=signal(false);
 loadError=signal('');error=signal('');notice=signal('');
 model:EmployeeInput={username:'',password:'',rol:'LECTOR'};
 issues(){return employeeErrors(this.model);}
 constructor(){void this.load();}
 async load(){
  if(this.loading())return;
  this.loading.set(true);this.loadError.set('');
  try{this.employees.set(await this.service.list());}
  catch(e){this.loadError.set(errorMessage(e));}finally{this.loading.set(false);}
 }
 async save(){
  if(this.saving())return;
  this.error.set('');this.notice.set('');
  if(this.issues().length){this.error.set(this.issues().join(' '));return;}
  this.saving.set(true);
  try{
   const employee=await this.service.create({...this.model});
   this.model={username:'',password:'',rol:'LECTOR'};
   this.form?.resetForm(this.model);
   this.notice.set('Empleado '+employee.username+' creado como '+employee.rol+'. Ya puede iniciar sesión con la contraseña asignada.');
   await this.load();
  }catch(e){this.model.password='';this.error.set(errorMessage(e));}
  finally{this.saving.set(false);}
 }
}

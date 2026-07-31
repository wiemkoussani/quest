import { ModuleWithProviders, NgModule } from '@angular/core';
import { ScreenLockComponent } from './components/screen-lock.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { SweetAlert2Module } from '@sweetalert2/ngx-sweetalert2';

@NgModule({
  declarations: [ScreenLockComponent],
  imports: [CommonModule, FormsModule, DialogModule, InputTextModule, ButtonModule, SweetAlert2Module.forRoot()],
  exports: [ScreenLockComponent],
  providers: [],
})
export class ScreenLockLibModule {}

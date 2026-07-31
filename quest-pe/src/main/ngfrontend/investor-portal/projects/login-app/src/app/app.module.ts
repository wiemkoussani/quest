import { BrowserModule } from '@angular/platform-browser';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { CheckboxModule } from 'primeng/checkbox';
import { AppComponent } from './app.component';
import { DefaultPasswordComponent } from './default-password/default-password.component';
import { FormsModule } from '@angular/forms';
import { AppRoutingModule } from './app-routing.module';
import { LoginComponent } from './login/login.component';
import { HttpClientModule } from '@angular/common/http';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { UserPasswordService } from './services/user-password.service';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { NotFoundComponent } from './not-found/not-found.component';
import { NgIf } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { initializeCssConfig } from '../../../../src/app/shared/config/app-initializer';
import { CssService } from '../../../../src/app/shared/services/css.service';

@NgModule({
  declarations: [AppComponent, DefaultPasswordComponent, LoginComponent, ResetPasswordComponent, NotFoundComponent],
  imports: [
    BrowserModule,
    CheckboxModule,
    FormsModule,
    AppRoutingModule,
    HttpClientModule,
    ToastModule,
    BrowserAnimationsModule,
    NgIf,
    RouterOutlet,
    ToastModule,
    TranslatePipe,
  ],
  providers: [
    MessageService,
    {
      provide: APP_INITIALIZER,
      useFactory: initializeCssConfig,
      deps: [CssService],
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}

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
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { CssService } from 'src/app/utils/services/css.service';
import { CONFIG } from 'src/environments/config';
import { MessageService } from 'primeng/api';
import { ActivatedRoute } from '@angular/router';

export function initializeCssConfig(cssService: CssService, route: ActivatedRoute) {
  let client: string = CONFIG['client'];

  return () => {
    // Essayer d'extraire client param depuis le hash (routing n'est pas encore ajoutée ici )
    const hash = window.location.hash;
    if (hash.includes('?')) {
      const queryString = hash.split('?')[1];
      const params = new URLSearchParams(queryString);
      if (params.get('client')) {
        client = params.get('client')!;
      }
    }
    return cssService
      .fetchCssValuesFromCouchDB(client)
      .then((data) => {
        // Use the fetched data as needed
        cssService.setCssValues(data); // Move this line inside the .then() block
        console.log(data);
      })
      .catch((error) => {
        console.error('Error fetching data:', error);
      });
  };
}

@NgModule({
  declarations: [AppComponent, DefaultPasswordComponent, LoginComponent, ResetPasswordComponent],
  imports: [
    BrowserModule,
    CheckboxModule,
    FormsModule,
    AppRoutingModule,
    HttpClientModule,
    ToastModule,
    BrowserAnimationsModule,
  ],
  providers: [
    MessageService,
    {
      provide: APP_INITIALIZER,
      useFactory: initializeCssConfig,
      deps: [CssService, ActivatedRoute],
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}

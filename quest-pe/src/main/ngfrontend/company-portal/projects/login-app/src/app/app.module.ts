import { BrowserModule } from '@angular/platform-browser';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { AppComponent } from './app.component';
import { FormsModule } from '@angular/forms';
import { AppRoutingModule } from './app-routing.module';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { LoginComponent } from './login/login.component';
import { ToastModule } from 'primeng/toast';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CheckboxModule } from 'primeng/checkbox';
import { DefaultPasswordComponent } from './default-password/default-password.component';
import { AccordionModule } from 'primeng/accordion';
import { CommonModule, NgIf } from '@angular/common';
import { RouterModule, RouterOutlet } from '@angular/router'; // accordion and accordion tab
import { CONFIG } from 'src/environments/config';
import { CssService } from 'src/app/utils/services/css.service';
import { initializeApp } from '../../../../src/app/utils/config/app-initializer';
import { QuestConfigService } from '../../../../src/app/utils/services/quest-config.service';
import { TranslateLoader, TranslateModule, TranslateService } from '@ngx-translate/core';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { MessageService } from 'primeng/api';

const clientName = CONFIG['client'];
export function initializeCssConfig(cssService: CssService) {
  console.log(clientName);
  return () => {
    return cssService
      .fetchCssValuesFromCouchDB(clientName)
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
export function HttpLoaderFactory(httpClient: HttpClient) {
  return new TranslateHttpLoader(httpClient, '../../company-portal/company-portal/assets/i18n/', '.json');
}

@NgModule({
  declarations: [AppComponent, LoginComponent, DefaultPasswordComponent, ResetPasswordComponent],
  imports: [
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient],
      },
    }),
    AccordionModule,
    BrowserModule,
    FormsModule,
    AppRoutingModule,
    HttpClientModule,
    BrowserAnimationsModule,
    ToastModule,
    CheckboxModule,
    CommonModule,
    RouterModule,
    ToastModule,
    NgIf,
    RouterOutlet,
    ToastModule,
  ],
  providers: [
    MessageService,
    {
      provide: APP_INITIALIZER,
      useFactory: initializeCssConfig,
      deps: [CssService],
      multi: true,
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeApp,
      deps: [QuestConfigService, TranslateService],
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}

import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HTTP_INTERCEPTORS, HttpClient, HttpClientModule } from '@angular/common/http';
import { AppComponent } from './app.component';
import { CoreModule } from './core/core.module';
import { WindowModule } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TemplateModule } from './deliverables/template.module';
import { TextEditorComponent } from './utils/components/text-editor/text-editor.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { TaskModule } from './task/task.module';
import { TranslateLoader, TranslateModule, TranslatePipe, TranslateService } from '@ngx-translate/core';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { CompanyService } from './company/services/company.service';
import { SearchService } from './utils/services/search.service';
import { ParameterStorageService } from './utils/services/parameter-storage.service';
import { CompanyAndDealModule } from 'company-deal-lib';
import { DealService } from './deal/services/deal.service';
import { WorkflowService } from './workflow/services/workflow.service';
import { TeamService } from './team/services/team.service';
import { FeatureToggleService } from './utils/services/feature-toggle.service';
import { DealCompanyOverviewService } from './deal/services/deal-company-overview.service';
import { CONFIG } from '../environments/config';
import { CONFIG as CONFIG_OVERVIEW } from '../environments/overviewFieldsConfig';
import { CompanyModule } from './company/company.module';
import { TableModule } from 'primeng/table';
import { DealModule } from './deal/deal.module';
import { ContactOtherCompanyWindowDisplayService } from './utils/services/contact-otherCompany-window-display.service';
import { NotificationService } from './utils/services/notification.service';
import { AboutTheCompanyService } from './company/services/about-the-company-service';
import { FormBuilderService } from './company/services/form-builder-service';
import { PipelineService } from './company/services/pipeline-service';
import { UploadService } from './utils/services/upload-service';
import { PortfolioService } from './utils/services/portfolio.service';
import { SearchDirectiveModule } from './utils/directives/search.directive';
import { DateTransformerInterceptor } from './utils/interceptors/date-transformer.interceptor';
import { DatePipe } from '@angular/common';
import { QuestConfigService } from './utils/services/quest-config.service';
import { initializeApp } from './utils/config/app-initializer';
import { FileInterceptor } from './utils/interceptors/file.interceptor';
import { ExpiredSessionInterceptor } from './utils/interceptors/expiredSessionInterceptor';
import { CssService } from './utils/services/css.service';
import { initializeCssConfig } from '../../projects/login-app/src/app/app.module';

export function HttpLoaderFactory(httpClient: HttpClient) {
  return new TranslateHttpLoader(httpClient, '../../company-portal/company-portal/assets/i18n/', '.json');
}
@NgModule({
  declarations: [AppComponent, TextEditorComponent],
  imports: [
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient],
      },
    }),
    BrowserModule,
    BrowserAnimationsModule,
    FormsModule,
    CoreModule,
    HttpClientModule,
    WindowModule,
    TemplateModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    DialogModule,
    ButtonModule,
    TaskModule,
    CompanyAndDealModule,
    CompanyModule,
    TableModule,
    DealModule,
    SearchDirectiveModule,
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ExpiredSessionInterceptor,
      multi: true,
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: DateTransformerInterceptor,
      multi: true,
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: FileInterceptor,
      multi: true,
    },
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
    {
      provide: 'TranslateService',
      useClass: TranslateService,
    },
    {
      provide: 'TranslatePipe',
      useClass: TranslatePipe,
    },
    { provide: 'CompanyService', useClass: CompanyService },
    {
      provide: 'SearchService',
      useClass: SearchService,
    },
    DatePipe,
    { provide: 'NotificationService', useExisting: NotificationService },
    { provide: 'GlobalMessageService', useExisting: GlobalMessageService },
    { provide: 'ParameterStorageService', useExisting: ParameterStorageService },
    { provide: 'DealService', useClass: DealService },
    { provide: 'TeamService', useClass: TeamService },
    { provide: 'WorkflowService', useClass: WorkflowService },
    { provide: 'FeatureToggleService', useClass: FeatureToggleService },
    { provide: 'DealCompanyOverviewService', useExisting: DealCompanyOverviewService },
    { provide: 'CONFIG', useValue: CONFIG },
    { provide: 'CONFIG_OVERVIEW', useValue: CONFIG_OVERVIEW },
    { provide: 'ContactOtherCompanyWindowDisplayService', useClass: ContactOtherCompanyWindowDisplayService },
    { provide: 'AboutTheCompanyService', useClass: AboutTheCompanyService },
    { provide: 'FormBuilderService', useClass: FormBuilderService },
    { provide: 'PipelineService', useClass: PipelineService },
    { provide: 'UploadService', useClass: UploadService },
    { provide: 'PortfolioService', useClass: PortfolioService },
    { provide: 'QuestConfigService', useExisting: QuestConfigService },
  ],
  bootstrap: [AppComponent],
  exports: [],
})
export class AppModule {}

import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { APP_INITIALIZER, NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AppComponent } from './app.component';
import { HomeComponent } from './core/home/home.component';
import { MenuModule } from 'primeng/menu';
import { MenubarModule } from 'primeng/menubar';
import { ButtonModule } from 'primeng/button';
import { ConfirmationService, MessageService } from 'primeng/api';
import { UserService } from './shared/services/user.service';
import { HTTP_INTERCEPTORS, HttpClient, HttpClientModule } from '@angular/common/http';
import { ProfileService } from './fund/services/profile.service';

import { FundPortfolioService } from './fund/services/portfolio.service';
import { CashflowService } from './fund/services/cashflows.service';
import { ShareholdingService } from './fund/services/shareholding.service';
import { CapcallanddestributionsService } from './fund/services/capcallanddestributions.service';

import { FundService } from './shared/services/fund.service';
import { ComparatorService } from './comparator/comparator/services/comparator.service';

import { DashboardService } from './dashboard/services/dashboard.service';

import { SelectButtonModule } from 'primeng/selectbutton';

import { HomeService } from './core/services/home.service';
import { CustomAutoCompleteModule } from './core/CustomAutocomplete/autocomplete';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { CarouselModule } from 'primeng/carousel';
import { ObjectUtils } from 'primeng/utils';
import { LoadingBarHttpClientModule } from '@ngx-loading-bar/http-client';

import { NumberFormatPipeModule } from './shared/pipes/number-format.pipe';

import { ExportService } from './shared/services/export.service';
import { TextLimitPipeModule } from './shared/pipes/text-limit.pipe';
import { TranslateHttpLoader } from '@ngx-translate/http-loader';
import { CoreModule } from './core/core.module';
import { SharedModule } from './shared/shared.module';
import { TranslateLoader, TranslateModule, TranslatePipe, TranslateService } from '@ngx-translate/core';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { AppRoutingModule } from './app-rooting.module';
import { CONFIG_WEBSOCKET } from './shared/config/websocket.config';
import { UploadService } from './shared/services/upload.service';
import { ConversationService } from './real-time-chat/services/conversation.service';
import { NotificationService } from './shared/services/notification.service';
import { LazyLoadService } from './shared/services/lazy-load.service';
import { FeatureToggleService } from './shared/services/feature-toggle.service';
import { GlobalMessageService } from './shared/services/global-message.service';
import { TranslatePipeModule } from 'utils-lib';
import { QuestConfigService } from './shared/services/quest-config.service';
import { initializeApp, initializeCssConfig } from './shared/config/app-initializer';
import { FileInterceptor } from './shared/interceptors/file.interceptor';
import { CHAT_VIEW_CONFIG } from './shared/config/chat-view.config';
import { ToastModule } from 'primeng/toast';
import { TableColumnEditorBackendService } from './table/service/table-column-editor-backend.service';
import { CONFIG } from '../environments/config';
import { SharedAuditService } from './shared/services/shared-audit.service';
import { CssService } from './shared/services/css.service';

export function HttpLoaderFactory(httpClient: HttpClient) {
  return new TranslateHttpLoader(httpClient, '../../portals/investor-portal/assets/i18n/', '.json');
}

@NgModule({
  declarations: [AppComponent, HomeComponent],

  imports: [
    BrowserModule,
    FormsModule,
    AutoCompleteModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    MenuModule,
    MenubarModule,
    ButtonModule,
    HttpClientModule,
    SelectButtonModule,
    LoadingBarHttpClientModule,
    CustomAutoCompleteModule,
    CarouselModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    SharedModule,
    CoreModule,
    TranslateModule.forRoot({
      loader: {
        provide: TranslateLoader,
        useFactory: HttpLoaderFactory,
        deps: [HttpClient],
      },
    }),
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    TranslatePipeModule,
    ToastModule,
  ],

  providers: [
    UploadService,
    MessageService,
    ConfirmationService,
    UserService,
    FundService,
    ProfileService,
    FundPortfolioService,
    CashflowService,
    ShareholdingService,
    CapcallanddestributionsService,
    ComparatorService,
    DashboardService,
    HomeService,
    ObjectUtils,
    ExportService,

    { provide: 'CONFIG_WEBSOCKET', useValue: CONFIG_WEBSOCKET },
    { provide: 'CHAT_VIEW_CONFIG', useValue: CHAT_VIEW_CONFIG },
    { provide: 'UploadService', useClass: UploadService },
    { provide: 'ConversationService', useExisting: ConversationService },
    { provide: 'MessageService', useExisting: MessageService },
    { provide: 'NotificationService', useExisting: NotificationService },
    { provide: 'TranslateService', useClass: TranslateService },
    { provide: 'ModuleLoadServiceInterface', useClass: LazyLoadService },
    { provide: 'FeatureToggleService', useClass: FeatureToggleService },
    { provide: 'GlobalMessageService', useExisting: GlobalMessageService },
    { provide: 'TableColumnEditorBackendService', useClass: TableColumnEditorBackendService },
    { provide: 'ProfileService', useClass: ProfileService },
    { provide: 'DashboardService', useClass: DashboardService },
    { provide: 'FundService', useClass: FundService },
    { provide: 'CONFIG', useValue: CONFIG },
    { provide: 'QuestConfigService', useExisting: QuestConfigService },
    { provide: 'SharedAuditService', useExisting: SharedAuditService },
    {
      provide: 'TranslatePipe',
      useClass: TranslatePipe,
    },
    {
      provide: APP_INITIALIZER,
      useFactory: initializeApp,
      deps: [QuestConfigService, TranslateService],
      multi: true,
    },
    {
      provide: 'TranslatePipe',
      useClass: TranslatePipe,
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
  ],

  // entryComponents: [],NgxIntlTelInputModule
  bootstrap: [AppComponent],
})
export class AppModule {}

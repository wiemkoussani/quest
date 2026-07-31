import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './login/login.component';
import { LoadingBarHttpClientModule } from '@ngx-loading-bar/http-client';
import { MenubarModule } from 'primeng/menubar';
import { ToolbarModule } from 'primeng/toolbar';
import { SelectButtonModule } from 'primeng/selectbutton';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { MenuModule } from 'primeng/menu';
import { CarouselModule } from 'primeng/carousel';
import { ButtonModule } from 'primeng/button';
import { BlockUIModule } from 'primeng/blockui';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { TranslateModule } from '@ngx-translate/core';

import { CustomAutoCompleteModule } from './CustomAutocomplete/autocomplete';
import { FundRaisingOpportunityService } from '../fund-raising-opportunity/services/fund-raising-opportunity.service';
import { LimitToPipeModule, WindowModule } from 'window-lib';
import { ToastModule } from 'primeng/toast';
import { InvestmentCashflowsService } from '../investment-cashflows/services/investment-cashflows.service';
import { DialogModule } from 'primeng/dialog';
import { CrmMailingModule } from '../crm-mailing/crm-mailing.module';
import { LOADING_BAR_CONFIG } from '@ngx-loading-bar/core';
import { SidebarModule } from 'primeng/sidebar';
import { SlideMenuModule } from 'primeng/slidemenu';
import { PanelMenuModule } from 'primeng/panelmenu';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { PipelineModule } from '../pipeline/pipeline.module';
import { GlobalSearchModule } from 'utils-lib';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import {IaChatModule} from "../ia-chat/ia-chat.module";

@NgModule({
  imports: [
    CommonModule,
    LoadingBarHttpClientModule,
    MenubarModule,
    FormsModule,
    CustomAutoCompleteModule,
    ToolbarModule,
    SelectButtonModule,
    OverlayPanelModule,
    MenuModule,
    CarouselModule,
    ButtonModule,
    BlockUIModule,
    ProgressSpinnerModule,
    TranslateModule,
    LimitToPipeModule,
    ToastModule,
    DialogModule,
    ToastModule,
    CrmMailingModule,
    SidebarModule,
    PanelMenuModule,
    SlideMenuModule,
    ToggleButtonModule,
    PipelineModule,
    GlobalSearchModule,
    WindowModule,
    IaChatModule,
  ],
  declarations: [HomeComponent, LoginComponent],
  providers: [
    { provide: LOADING_BAR_CONFIG, useValue: { latencyThreshold: 100 } },
    FundRaisingOpportunityService,
    InvestmentCashflowsService,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  bootstrap: [HomeComponent],
})
export class CoreModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}

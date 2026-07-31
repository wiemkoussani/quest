import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GoogleApiConfigurationStepsComponent } from './components/google-api-configuration-steps/google-api-configuration-steps.component';
import { ZoomApiConfigurationStepsComponent } from './components/zoom-api-configuration-steps/zoom-api-configuration-steps.component';
import { MicrosoftApiConfigurationStepsComponent } from './components/microsoft-api-configuration-steps/microsoft-api-configuration-steps.component';
import { StepsModule } from 'primeng/steps';
import { ButtonModule } from 'primeng/button';
import { SharedModule } from 'primeng/api';
import { InputTextModule } from 'primeng/inputtext';
import { InputValidationDirectiveModule } from 'utils-lib';
import { PaginatorModule } from 'primeng/paginator';
import { TranslateModule } from '@ngx-translate/core';
import { AccordionModule } from 'primeng/accordion';

@NgModule({
  declarations: [
    GoogleApiConfigurationStepsComponent,
    ZoomApiConfigurationStepsComponent,
    MicrosoftApiConfigurationStepsComponent,
  ],
  imports: [
    CommonModule,
    StepsModule,
    ButtonModule,
    SharedModule,
    InputTextModule,
    InputValidationDirectiveModule,
    PaginatorModule,
    TranslateModule,
    AccordionModule,
  ],
})
export class ApiConfigurationStepsModule {}

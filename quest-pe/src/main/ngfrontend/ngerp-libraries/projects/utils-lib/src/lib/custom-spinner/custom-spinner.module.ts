import { ModuleWithProviders, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CustomSpinnerComponent } from './components/custom-spinner/custom-spinner.component';
import { NgxSpinnerModule } from 'ngx-spinner';
import { TranslatePipeModule } from '../pipes/translate.pipe';

@NgModule({
  declarations: [CustomSpinnerComponent],
  imports: [CommonModule, NgxSpinnerModule, TranslatePipeModule],
  exports: [CustomSpinnerComponent],
})
export class CustomSpinnerModule {
  public static forRoot(TranslatePipe, TranslateService, FeatureToggleService): ModuleWithProviders<any> {
    return {
      ngModule: CustomSpinnerModule,
      providers: [
        { provide: 'TranslatePipe', useClass: TranslatePipe },
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'FeatureToggleService', useClass: FeatureToggleService },
      ],
    };
  }
}

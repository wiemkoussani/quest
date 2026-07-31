import { ModuleWithProviders, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SearchAutoCompleteComponent } from './components/search-auto-complete/search-auto-complete.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { SearchDirectiveModule } from '../search-directive/search-directive.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TooltipModule } from 'primeng/tooltip';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TranslatePipeModule } from '../pipes/translate.pipe';
import { ContactOtherCompanyWindowDisplayDirectiveModule } from './directives/contact-otherCompany-window-display.directive';
import { CustomSearchAutoCompleteComponent } from './components/custom-search-auto-complete/custom-search-auto-complete.component';

@NgModule({
  declarations: [SearchAutoCompleteComponent, CustomSearchAutoCompleteComponent],
  exports: [SearchAutoCompleteComponent, CustomSearchAutoCompleteComponent],
  imports: [
    TranslatePipeModule,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    AutoCompleteModule,
    SearchDirectiveModule,
    TooltipModule,
    InputTextModule,
    ConfirmDialogModule,
    ContactOtherCompanyWindowDisplayDirectiveModule,
  ],
})
export class GlobalSearchModule {
  public static forRoot(
    SearchService,
    UploadService,
    TranslateService,
    SearchAutoCompleteService,
    ContactOtherCompanyWindowDisplayService,
    PermissionService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: GlobalSearchModule,
      providers: [
        { provide: 'SearchService', useClass: SearchService },
        { provide: 'UploadService', useClass: UploadService },
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'SearchAutoCompleteService', useClass: SearchAutoCompleteService },
        { provide: 'PermissionService', useClass: PermissionService },
        { provide: 'ContactOtherCompanyWindowDisplayService', useClass: ContactOtherCompanyWindowDisplayService },
      ],
    };
  }
}

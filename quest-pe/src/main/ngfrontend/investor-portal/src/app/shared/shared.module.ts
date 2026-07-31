import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NumberFormatPipeModule } from './pipes/number-format.pipe';
import { TextLimitPipeModule } from './pipes/text-limit.pipe';
import { FormsModule } from '@angular/forms';
import { CustomTreeComponent } from './components/custom-tree/custom-tree.component';
import { CustomStepsModule } from './components/CustomSteps/steps';
import { DropdownTreeComponent } from './components/dropdown-tree/dropdown-tree.component';
import { MailComponent } from './components/mail/mail.component';
import { PhoneComponent } from './components/phone/phone.component';
import { TextEditorComponent } from './components/text-editor/text-editor.component';
import { WindowModule } from './components/window/window.module';
import { ChipsModule } from 'primeng/chips';
import { ButtonModule } from 'primeng/button';
import { TreeModule } from 'primeng/tree';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { CheckboxModule } from 'primeng/checkbox';
import { NgxIntlTelInputModule } from 'ngx-intl-tel-input-gg';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { MultipleValuesGridColumnComponent } from './components/multiple-values-grid-column/multiple-values-grid-column.component';
import { MultipleValuesGridColumnDirectiveModule } from './directives/multiple-values-grid-column.directive';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { ExpiredSessionInterceptor } from './interceptors/expiredSessionInterceptor';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CustomStepsModule,
    NumberFormatPipeModule,
    TextLimitPipeModule,
    WindowModule,
    ChipsModule,
    ButtonModule,
    TreeModule,
    OverlayPanelModule,
    CheckboxModule,
    NgxIntlTelInputModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    DialogModule,
    AutoCompleteModule,
    MultipleValuesGridColumnDirectiveModule,
  ],
  declarations: [
    CustomTreeComponent,
    DropdownTreeComponent,
    MailComponent,
    PhoneComponent,
    TextEditorComponent,
    MultipleValuesGridColumnComponent,
  ],
  // entryComponents: [
  //   CustomTreeComponent,
  //   DropdownTreeComponent,
  //   MailComponent,
  //   PhoneComponent,
  //   TextEditorComponent,
  //   MultipleValuesGridColumnComponent,
  // ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: ExpiredSessionInterceptor,
      multi: true,
    },
  ],
})
export class SharedModule {}

import { ModuleWithProviders, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { ListboxModule } from 'primeng/listbox';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { DynamicWindowComponent } from './component/dynamic-window/dynamic-window.component';
import { DynamicModalComponent } from './component/dynamic-modal/dynamic-modal.component';
import { ConfirmationDialogMsgContainerComponent } from './component/confirmation-dialog-msg-container/confirmation-dialog-msg-container.component';
import { FroalaViewModule } from 'angular-froala-wysiwyg';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';
import { DynamicWindowHeaderComponent } from './component/dynamic-window-header/dynamic-window-header.component';
import { TranslatePipeModule } from './pipe/translate.pipe';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { BrowserModule } from '@angular/platform-browser';
import { SharedModule } from 'primeng/api';
import { DialogService } from 'primeng/dynamicdialog';
import { MinimizeWindowComponent } from './component/minimize-window/minimize-window.component';
import { CarouselModule } from 'primeng/carousel';
import { LimitToPipeModule } from './pipe/limit-to.pipe';

@NgModule({
  imports: [
    SharedModule,
    CommonModule,
    BrowserModule,
        BrowserAnimationsModule,
    FormsModule,
    InputTextModule,
    ListboxModule,
    ButtonModule,
    DialogModule,
    FroalaViewModule,
    CheckboxModule,
    TooltipModule,
    TranslatePipeModule,
    BrowserAnimationsModule,
    ButtonModule,
    CarouselModule,
    LimitToPipeModule,
  ],
  declarations: [
    DynamicWindowComponent,
    DynamicModalComponent,
    ConfirmationDialogMsgContainerComponent,
    DynamicWindowHeaderComponent,
    MinimizeWindowComponent,
  ],
  exports: [
    DynamicWindowComponent,
    DynamicModalComponent,
    ConfirmationDialogMsgContainerComponent,
    DynamicWindowHeaderComponent,
    MinimizeWindowComponent,
    CommonModule,
    BrowserAnimationsModule
    ]
})
export class WindowModule {
  public static forRoot(ModuleLoadServiceInterface, TranslateService, TranslatePipe): ModuleWithProviders<any> {
    return {
      ngModule: WindowModule,
      providers: [
        DialogService,
        { provide: 'ModuleLoadServiceInterface', useClass: ModuleLoadServiceInterface },
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'TranslatePipe', useClass: TranslatePipe },
      ],
    };
  }
}

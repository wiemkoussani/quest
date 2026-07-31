import { CUSTOM_ELEMENTS_SCHEMA, ModuleWithProviders, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConversationComponent } from './components/conversation/conversation.component';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MenubarModule } from 'primeng/menubar';
import { AccordionModule } from 'primeng/accordion';
import { MessagesComponent } from './components/messages/messages.component';
import { EditorModule } from 'primeng/editor';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { DialogModule } from 'primeng/dialog';
import { NewConversationComponent } from './components/new-conversation/new-conversation.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import {
  FroalaDirectiveModule,
  GlobalSearchModule,
  HighlightePipeModule,
  InputValidationDirectiveModule,
  QuestTableModule,
  SearchDirectiveModule,
  StripHtmlPipeModule,
  TableFilterDirectiveModule,
  TextLimitPipeModule,
  UploadFileModule,
} from 'utils-lib';

//import {TranslateModule} from '@ngx-translate/core';
import { InputTextModule } from 'primeng/inputtext';
import { AddMemberComponent } from './components/add-member/add-member.component';
import { CheckboxModule } from 'primeng/checkbox';
import { MenuModule } from 'primeng/menu';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TooltipModule } from 'primeng/tooltip';
import { MessageDocumentsComponent } from './components/message-documents/message-documents.component';
import { VirtualScrollerModule } from 'primeng/virtualscroller';
import { ListboxModule } from 'primeng/listbox';
import { PaginatorModule } from 'primeng/paginator';
import { TabViewModule } from 'primeng/tabview';
import { ButtonModule } from 'primeng/button';
import { GroupDetailsComponent } from './components/group-details/group-details.component';

import { RadioButtonModule } from 'primeng/radiobutton';
import { ToastModule } from 'primeng/toast';
import { TranslatePipeModule } from './pipes/translate.pipe';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';

@NgModule({
  declarations: [
    ConversationComponent,
    MessagesComponent,
    NewConversationComponent,
    AddMemberComponent,
    MessageDocumentsComponent,
    GroupDetailsComponent,
    //MessageRefDirective,
  ],
  imports: [
    TranslatePipeModule,
    DialogModule,
    CommonModule,
    ScrollPanelModule,
    TableModule,
    FormsModule,
    ReactiveFormsModule,
    MenubarModule,
    AccordionModule,
    EditorModule,
    AutoCompleteModule,
    ToastModule,
    ConfirmDialogModule,
    UploadFileModule,
    InputValidationDirectiveModule,
    InputTextModule,
    CheckboxModule,
    MenuModule,
    OverlayPanelModule,
    TooltipModule,
    TextLimitPipeModule,
    HighlightePipeModule,
    StripHtmlPipeModule,
    VirtualScrollerModule,
    ListboxModule,
    PaginatorModule,
    SearchDirectiveModule,
    TabViewModule,
    ButtonModule,
    TableFilterDirectiveModule,
    FroalaDirectiveModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    QuestTableModule,
    RadioButtonModule,
    GlobalSearchModule,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class RealTimeChatModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
  public static forRoot(
    TranslateService,
    CONFIG_WEBSOCKET,
    CHAT_VIEW_CONFIG,
    GlobalMessageService,
    SharedAuditService,
  ): ModuleWithProviders<any> {
    return {
      ngModule: RealTimeChatModule,
      providers: [
        { provide: 'TranslateService', useClass: TranslateService },
        { provide: 'CONFIG_WEBSOCKET', useValue: CONFIG_WEBSOCKET },
        { provide: 'CHAT_VIEW_CONFIG', useValue: CHAT_VIEW_CONFIG },
        { provide: 'GlobalMessageService', useClass: GlobalMessageService },
        { provide: 'SharedAuditService', useClass: SharedAuditService },
      ],
    };
  }
}

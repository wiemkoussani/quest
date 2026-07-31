import { CUSTOM_ELEMENTS_SCHEMA, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { PostListComponent } from './components/post-list/post-list.component';
import { AddPostComponent } from './components/add-post/add-post.component';
import { CommentListComponent } from './components/comment-list/comment-list.component';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { GlobalSearchModule, TextLimitPipeModule, UploadFileModule, QuestTableModule } from 'utils-lib';
import { MenubarModule } from 'primeng/menubar';
import { TranslateModule } from '@ngx-translate/core';
import { PostDetailComponent } from './components/post-detail/post-detail.component';
import { AddCommentComponent } from './components/add-comment/add-comment.component';
import { TabViewModule } from 'primeng/tabview';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { MenuModule } from 'primeng/menu';
import { ToastModule } from 'primeng/toast';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TooltipModule } from 'primeng/tooltip';
import { defineElement } from '@lordicon/element';
import lottie from 'lottie-web';
import { RadioButtonModule } from 'primeng/radiobutton';
import { ButtonModule } from 'primeng/button';
import { MessagesModule } from 'primeng/messages';

@NgModule({
  declarations: [PostListComponent, AddCommentComponent, AddPostComponent, CommentListComponent, PostDetailComponent],
  imports: [
    CommonModule,
    QuestTableModule,
    TableModule,
    FormsModule,
    TabViewModule,
    ReactiveFormsModule,
    ConfirmDialogModule,
    ScrollPanelModule,
    MatFormFieldModule,
    MatSelectModule,
    FroalaViewModule,
    FroalaEditorModule,
    UploadFileModule,
    MenubarModule,
    OverlayPanelModule,
    MenuModule,
    TranslateModule,
    ToastModule,
    AutoCompleteModule,
    TooltipModule,
    TextLimitPipeModule,
    RadioButtonModule,
    ButtonModule,
    MessagesModule,
    GlobalSearchModule,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
})
export class ForumModule {
  constructor() {
    defineElement(lottie.loadAnimation);
  }
}

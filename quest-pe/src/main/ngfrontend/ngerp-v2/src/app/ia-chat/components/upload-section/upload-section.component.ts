import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { FileUpload } from 'primeng/fileupload';
import { DomSanitizer } from '@angular/platform-browser';
import { DocumentUploadService } from '../../services/document-upload.service';
import { ConfirmationService } from 'primeng/api';
import { AIConversation } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/chatbot/ai-conversation';
import { AiConversationService } from '../../services/ai-conversation.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-upload-section',
  templateUrl: './upload-section.component.html',
  styleUrl: './upload-section.component.css',
})
export class UploadSectionComponent implements OnInit {
  /****************************** conversation section *************************************/
  conversations: AIConversation[] = [];
  /*******************************section upload document****************************************/
  @ViewChild('localUploader') localUploader!: FileUpload;
  uploadedDocument: any = null;
  uploadStatus: string = '';
  selectedUploadingMethod: string | null = null;
  displayUploadSection: boolean = true;
  // isUploadedDocument: boolean = false;
  @ViewChild('chatSectionContainer', { read: ViewContainerRef }) container!: ViewContainerRef;
  isUploading: boolean = false;
  uploadedFileName = '';
  selectedConversationId: number | null = null;
  openMenuId: number | null = null;
  visible: boolean = false;
  confirmingConversationId: number | null = null;
  protected conversationId: number;
  protected isUploadedDocument: boolean;

  constructor(
    private sanitizer: DomSanitizer,
    private conversationService: AiConversationService,
    private documentUploadService: DocumentUploadService,
    private confirmationService: ConfirmationService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    this.getConversations();
  }

  selectConversation(conversationId: any) {
    this.displayUploadSection = false;
    console.log('selectConversation', conversationId);
    this.selectedConversationId = conversationId;
    this.conversationId = conversationId;
  }

  getConversations() {
    this.conversationService.getRagConversations().subscribe({
      next: (conversations) => {
        this.conversations = conversations;
        console.log(this.conversations);
      },
    });
  }

  deleteConversation(conversationId: number): void {
    this.conversationService.deleteConversationById(conversationId).subscribe({
      next: () => {
        console.log('deleteConversation', conversationId);

        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Conversation deleted successfully',
          'DELETE CONVERSATION',
        );

        if (this.selectedConversationId === conversationId) {
          this.displayUploadSectionFn();
        }

        this.getConversations();
      },
      error: (err) => {
        console.error('Failed to delete conversation:', err);
      },
    });

    this.openMenuId = null;
  }

  confirmDelete(conversationId: number): void {
    console.log('Record deleted');
    this.confirmingConversationId = null; // Close the inline confirmation box
    console.log('Attempting to delete conversation:', conversationId);
    this.deleteConversation(conversationId);
  }

  onSelectUploadMethode(event: any, method: string) {
    this.selectedUploadingMethod = method;
    this.uploadedDocument = null;
    this.uploadStatus = 'Uploading...';

    if (method !== 'local') this.localUploader.clear();
    this.isUploading = true;
    console.log('this.isUploading =', this.isUploading);
    const file: File = event.files[0];
    if (!file) {
      this.uploadStatus = 'No file selected';
      return;
    }

    console.log('Attempting to upload to Quest...');

    this.documentUploadService.uploadDocuments(false, true, [file]).subscribe({
      next: (response) => {
        console.log('Upload successful:', response);
        this.uploadedDocument = response;
        this.uploadStatus = `Upload successful! Document ID: ${response.id}`;
        this.uploadedFileName = event.files?.[0]?.name || '';

        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Document uploaded successfully',
        );
        this.isUploading = false;
        console.log('this.isUploading =', this.isUploading);
      },
      error: (err) => {
        console.error('Upload failed:', err);
        this.uploadStatus = `Upload failed: ${err.error?.message || err.message}`;
      },
    });

    console.log('this.isUploading =', this.isUploading);
  }
  /**************** upload external document ***************************/
  onUploadDocument(event: any) {
    const files: File[] = event.files;
    const file: File = files && files.length > 0 ? files[0] : null;

    if (file && this.selectedUploadingMethod) {
      if (this.uploadedDocument.id) {
        this.isUploading = true;

        this.conversationService.createUploadModeConversation(this.uploadedDocument.id).subscribe({
          next: (conversationId) => {
            this.isUploadedDocument = true;
            this.isUploading = false;
            this.conversationId = conversationId;
            this.selectedConversationId = conversationId;
            console.log('Conversation id', conversationId);

            this.displayUploadSection = false;
            this.getConversations();
          },
          error: (error) => {
            this.isUploading = false;
            this.showErrorWithNotification(error);
          },
          complete: () => {
            console.log('Upload observable completed');
          },
        });
      }
    }
  }

  resetFileInput() {
    if (this.selectedUploadingMethod === 'local') {
      this.localUploader.clear();
      this.isUploading = false;
    }
  }

  /**************** select internal documents ***************************/

  chooseDocumentFromQuest() {
    this.conversationService.createSelectModeConversation().subscribe({
      next: (conversationId) => {
        if (conversationId) {
          this.isUploadedDocument = false;
          // this.convertToDataUrl(file);
          this.conversationId = conversationId;
          this.selectedConversationId = conversationId;
          console.log('Conversation id ', conversationId);

          this.displayUploadSection = false;
          this.getConversations();
          console.log('Conversation id after choosing from quest :', conversationId);
        }
      },
      error: (error) => {
        this.showErrorWithNotification(error);
      },
      complete: () => {
        // Optional: Action to take after upload completes (success or error)
        console.log('Upload observable completed');
      },
    });
  }

  displayUploadSectionFn() {
    this.displayUploadSection = true;
  }

  private showErrorWithNotification(error: any) {
    const errorMessage = error.error?.message || error.statusText || 'Unknown error occurred';
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, errorMessage);
    console.error('Error:', errorMessage);
  }
  /**************** all internal documents ***************************/
  protected allDocumentsFromQuest() {
    this.conversationService.createAllModeConversation().subscribe({
      next: (conversationId) => {
        if (conversationId) {
          this.isUploadedDocument = false;
          this.conversationId = conversationId;
          this.selectedConversationId = conversationId;
          console.log('Conversation id ', conversationId);

          this.displayUploadSection = false;
          this.getConversations();
          console.log('Conversation id after choosing from quest :', conversationId);
        }
      },
      error: (error) => {
        this.showErrorWithNotification(error);
      },
      complete: () => {
        // Optional: Action to take after upload completes (success or error)
        console.log('Upload observable completed');
      },
    });
  }
}

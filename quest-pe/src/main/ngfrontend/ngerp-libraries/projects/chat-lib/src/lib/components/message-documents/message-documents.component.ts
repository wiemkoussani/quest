import { Component, Inject, Input, OnInit } from '@angular/core';
import { WindowService, WindowConfigService } from 'window-lib';
import { saveAs } from 'file-saver';
import { ConversationServiceInterface } from '../../interfaces/conversation.service.interface';
import { UploadServiceInterface, DocumentPreviewComponent } from 'utils-lib';

@Component({
  selector: 'app-message-documents',
  templateUrl: './message-documents.component.html',
  styleUrls: ['./message-documents.component.css'],
})
export class MessageDocumentsComponent implements OnInit {
  @Input() data: any;

  messages: any[];
  documents: any[] = [];
  currentMember: any;
  translationData: any;

  constructor(
    @Inject('ConversationService') private conversationService: ConversationServiceInterface,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    @Inject('UploadService') private uploadService: UploadServiceInterface,
    @Inject('TranslateService') private translate: any,
  ) {
    this.translate.get('CHAT').subscribe((res) => {
      this.translationData = res;
    });
  }

  ngOnInit(): void {
    this.conversationService.getCurrentMember().subscribe((data) => {
      this.currentMember = data;

      this.getMessageDocuments();
    });
  }
  async getMessageDocuments() {
    const messages = await this.conversationService
      .getMessageDocumentsByConversationId(this.data.conversation.id, this.currentMember.id)
      .toPromise();
    this.messages = messages.sort((a, b) => (a.sendingTime < b.sendingTime ? 1 : -1));
    this.documents = messages.flatMap((message) => message.documents.map((document) => document.document));
  }
  viewFile(id: number, name: string) {
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id, name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          'Preview',
        ),
      )
      .then((editWindow) => {});
  }
  downloadFile(fileId, fileName) {
    this.uploadService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
    });
  }
}

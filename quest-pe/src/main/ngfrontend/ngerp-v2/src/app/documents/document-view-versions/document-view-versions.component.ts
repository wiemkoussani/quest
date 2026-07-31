import { DocumentsService } from './../services/documents.service';
import { saveAs } from 'file-saver';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AddDocumentComponent, ADD_DOCUMENT_CONFIG, DocumentPreviewComponent, AuditComponent } from 'utils-lib';
import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { SharedAuditService } from '../../utils/services/shared-audit.service';
import { isNil } from 'lodash';
import { WindowConfigService, WindowService } from 'window-lib';
@Component({
  selector: 'app-document-view-versions',
  templateUrl: './document-view-versions.component.html',
  styleUrls: ['./document-view-versions.component.css'],
})
export class DocumentViewVersionsComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  file: any;
  versions: any[] = [];
  documents: any[] = [];
  dealId: number;
  africinvestEntity: any;

  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private documentsService: DocumentsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.file = this.data.file;
    let fileId = isNil(this.file.parentDocument) ? this.file.id : this.file.parentDocument.id;
    this.documentsService.getDocumentVersionList(fileId).subscribe((res) => {
      this.versions = res;
      fileId == this.file.id ? this.versions.unshift(this.file) : this.versions.unshift(this.file.parentDocument);
      this.versions = [...this.versions.sort((a, b) => b.uploadDate - a.uploadDate)];
    });
  }

  addVersion() {
    let title = 'Add Document';
    let data: any;
    data = { isAddVersionMode: true, document: this.file };
    console.log(data);

    this.windowService
      .openWindowDeprecated(
        AddDocumentComponent,
        data,
        this.windowConfigService.createConfig(ADD_DOCUMENT_CONFIG, title),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Document had been saved successfully',
            'Success',
          );
          this.reloadPage();
        });
      });
  }

  reloadPage() {
    let fileId = isNil(this.file.parentDocument) ? this.file.id : this.file.parentDocument.id;
    this.documentsService.getDocumentVersionList(fileId).subscribe((res) => {
      this.versions = res;
      fileId == this.file.id ? this.versions.unshift(this.file) : this.versions.unshift(this.file.parentDocument);
      this.dataChangeEvent.emit(this.versions[this.versions.length - 1]);
    });
  }

  viewFile(item) {
    this.windowService
      .openWindow(
        DocumentPreviewComponent,
        { id: item.id, name: item.name },
        this.windowConfigService.createConfig(
          {
            width: 1140,
            title: '',
          },
          `${item.name} Preview`,
        ),
      )
      .then((editWindow) => {});
  }

  downloadFile(item) {
    this.documentsService.downloadFile(item.id).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, item.name);
    });
  }
}

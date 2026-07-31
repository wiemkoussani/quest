import {
  ChangeDetectorRef,
  Component,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Optional,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { FileUploader } from 'ng2-file-upload';
import { HttpResponse } from '@angular/common/http';
import { globalMessageServiceInterface } from '../../interfaces/global-message-service.interface';
import { saveAs } from 'file-saver';
import { noop } from 'rxjs';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_EXTERNAL_SERVICES,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { UploadServiceInterface } from '../../interfaces/upload-service.interface';
import { FeatureToggleServiceInterface } from '../../../sectors-tree-directive/interfaces/feature-toggle-service.interface';
import { AppConstants } from '../../../config/AppConstants';
import { ModuleLoadServiceInterface } from '../../interfaces/module-load-service-interface';
import { DocumentManagementServiceInterface } from '../../interfaces/document-management.service.interface';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum, STableConfig, TableColumn } from 'models-lib';
import { TableColumnUploadFileService } from '../../services/table-column-upload-file.service';
import { TableColumnEditorBackendServiceInterface } from '../../../quest-table/interfaces/table-column-editor-backend.service.interface';
import { DocumentPreviewComponent } from '../../../document-preview/document-preview/document-preview.component';
import { LARGE, SMALL } from '../../../config/core.config';
import { GoogleDriveImportComponent } from '../google-drive-import/google-drive-import.component';

@Component({
  selector: 'app-upload-file',
  templateUrl: './upload-file.component.html',
  styleUrls: ['./upload-file.component.css'],
})
export class UploadFileComponent implements OnInit {
  @ViewChild('EditDocContainer', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @Input() data: any;
  @Input() isMultiple: boolean = true;
  @Input() isReadOnly: boolean = false;
  @Input() supportUpdateBtn: boolean = false;
  @Input() addDocumentRelated: boolean = false;
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  @Output() onDocumentsChange: EventEmitter<any> = new EventEmitter();
  @Output() onDocumentDelete = new EventEmitter<any>();
  @Output() documentCount: EventEmitter<any> = new EventEmitter<any>();
  @Input() isFromChat: boolean = false;
  @Input() isFromCustomFields: boolean = false;
  @Input() isFullDetailsGedMode: boolean = false;
  @Input() isSaveOnEdit: boolean = false;
  isLoading: boolean = false;
  uploadUrl: string = `${AppConstants.BASE_URL}/files/upload`;
  uploader: FileUploader = new FileUploader({ url: this.uploadUrl });
  hasBaseDropZoneOver: boolean = false;
  imgURL: string | ArrayBuffer;
  imagePath: File;
  withPrivate: boolean = false;
  originalDocuments: any[] = [];
  deletedDocs: number[] = [];
  forValidation: boolean;
  download: string;
  downloadAll: string;
  tableColumns: TableColumn[] = [];
  selectedFile: any;
  sTableConfig: STableConfig = {
    includeVisibilityModification: false,
    includePagination: false,
    rowNumberPerPage: 3,
    includeSort: true,
    isNoRecordsVisible: false,
    maxHeight: '300px',
    isSearchEnabled: false,
  };
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private cdr: ChangeDetectorRef,
    @Inject('TableColumnEditorBackendService')
    private tableColumnBackendService: TableColumnEditorBackendServiceInterface,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('DocumentManagementService') protected documentService: DocumentManagementServiceInterface,
    @Inject('UploadService') protected uploadService: UploadServiceInterface,
    private windowService: WindowService,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    private windowConfigService: WindowConfigService,
    @Inject('ModuleLoadServiceInterface') private moduleLoadService: ModuleLoadServiceInterface,
    @Optional() @Inject('TranslateService') private translateService?: any,
  ) {
    let translateData;
    this.translateService.get('BUTTON').subscribe((res) => {
      translateData = res;
    });
    this.download = translateData.DOWNLOAD;
    this.downloadAll = translateData.DOWNLOAD_ALL;
  }

  ngOnInit(): void {
    TableColumnUploadFileService.data = this.data;
    TableColumnUploadFileService.isMultiple = this.isMultiple;
    TableColumnUploadFileService.isReadOnly = this.isReadOnly;
    this.tableColumns = TableColumnUploadFileService.getTableColumnUploadFileServer();
    this.tableColumnBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.DOCUMENT_UPLOAD_STABLE,
      this.tableColumns,
    );
  }

  fileOverBase(e: any): void {
    this.hasBaseDropZoneOver = e;
  }

  async uploadFile() {
    this.isLoading = true;
    this.uploader.queue.map((file) => {
      if (!file.isUploaded) {
        let exists: boolean = false;
        if (this.data.documents != null && this.data.documents.length > 0) {
          this.data.documents.map((document) => {
            if (document.name == file.file.name) {
              exists = true;
            }
          });
        }
        if (!exists) {
          if (this.data.img) {
            this.displayImg(file);
          }
          //isFromChat same as isPrivate
          this.uploadService.uploadFile(file._file, this.isFromChat).subscribe(
            (res) => {
              if (res instanceof HttpResponse) {
                if (!this.isMultiple) this.data.documents.splice(0, this.data.documents.length);
                const index = this.data.img
                  ? this.data.documents.splice(0, 1, res.body) - 1
                  : this.data.documents.push(res.body) - 1;
                file.isUploaded = true;
                this.isLoading = false;
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Document(s) had been uploaded',
                  'Success',
                );
                this.onUploadFinished.emit();
                this.documentService.data = this.data;
                if (!(this.isFromChat || this.isFullDetailsGedMode)) {
                  this.editDocument(index);
                } else if (this.isFullDetailsGedMode) {
                  this.createEditDocumentWithNoSave(index);
                }
              }
            },
            (error1) => {
              switch (error1.status) {
                case 415: // UNSUPPORTED_MEDIA_TYPE
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'Document type is not supported',
                    'Error',
                  );
                  break;

                case 406: // NOT_ACCEPTABLE
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'Document maximum allowed size of 50 Mb was exceeded',
                    'Error',
                  );
                  break;

                case 400: // BAD_REQUEST
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'Invalid document submission. Please verify your file.',
                    'Error',
                  );
                  break;

                case 500: // INTERNAL_SERVER_ERROR
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'Server error occurred while processing your document',
                    'Error',
                  );
                  break;

                default:
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'An error occurred during document upload',
                    'Error',
                  );
              }
              file.isUploaded = true;
              this.isLoading = false;
            },
          );
        } else {
          let index = this.uploader.queue.findIndex((f) => f == file);
          this.uploader.queue.splice(index, 1);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Document(s) Already Exists',
            'Error',
          );
          this.isLoading = false;
        }
      }
    });
  }

  editDocument(index) {
    this.documentService.data = this.data;
    this.onDocumentsChange.emit();
    if (this.isFromCustomFields) {
      this.documentService.editDocumentWithNoSave(index).then(() => {
        this.cdr.detectChanges();
        this.onDocumentsChange.emit();
      });
    } else if (this.isSaveOnEdit) {
      this.documentService.editDocumentWithSave(index).then(() => {
        this.cdr.detectChanges();
      });
    } else {
      this.documentService.editDocumentWithNoSave(index).then(() => {
        this.cdr.detectChanges();
      });
    }
  }

  editDocumentWithNoSave(index) {
    this.documentService.data = this.data;
    this.documentService.editDocumentWithNoSave(index).then(() => {
      this.cdr.detectChanges();
    });
  }

  updateFile(item: any) {
    this.documentService.data = this.data;
    this.documentService.updateFile(item);
  }

  displayImg(file: any) {
    let reader = new FileReader();
    this.imagePath = file._file;
    reader.readAsDataURL(file._file);
    reader.onload = (_event) => {
      this.imgURL = reader.result;
    };
  }

  downloadFile(fileId, fileName) {
    this.uploadService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Document had been downloaded',
        'Success',
      );
    });
  }

  deleteFile(fileId: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete file ?').subscribe(() => {
      this.removeFile(fileId);
    });
  }

  removeFile(fileId: number) {
    this.originalDocuments.find((doc) => doc.id == fileId) ? this.deletedDocs.push(fileId) : noop();
    let index = this.data.documents.findIndex((d) => d.id == fileId);
    this.data.documents.splice(index, 1);
    if (this.isFullDetailsGedMode) {
      this.container.clear();
      this.setSelectedFile(0);
      this.createEditDocumentWithNoSave(0);
    }
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Document had been removed',
      'Success',
    );
    this.onDocumentDelete.emit(this.deletedDocs);
  }

  deleteImage() {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this picture ?')
      .subscribe(() => {
        if (this.data?.documents.length !== 0) {
          this.deleteFile(this.data.documents[0].id);
        }
        this.onDocumentDelete.emit(this.deletedDocs);
        this.data.image = null;
        this.imgURL = null;
      });
  }

  viewFile(id: number, name: string) {
    this.windowService
      .openWindow(
        DocumentPreviewComponent,
        { id, name },
        this.windowConfigService.createConfig({ width: 1140, title: '' }, `${name} Preview`),
      )
      .then((editWindow) => {});
  }

  createEditDocumentWithNoSave(index) {
    this.documentService.data = this.data;
    this.documentService.createEditDocumentWithNoSave(index, this.container);
    this.setSelectedFile(index);
  }

  setSelectedFile(index) {
    if (this.data.documents.length !== 0) {
      this.selectedFile = this.data.documents[index];
    }
  }

  responseIconList(state: string): string {
    switch (state) {
      case 'OnGoing':
        return 'fa fa-refresh response-item';
      case 'Current':
        return 'fa fa-refresh response-item';
      case 'Pending':
      case 'WAITING_FOR_VALIDATION':
        return 'fa fa-refresh response-item';
      case 'Refused':
        return 'fa fa-times response-item';
      case 'Obsolete':
        return 'fa fa-ban response-item';
      case 'Waiting':
        return 'fa fa-ban response-item';
      case 'Validated':
        return 'fa fa-check response-item';
      case 'Finished':
        return 'fa fa-check response-item';
      case 'Skipped':
        return 'fa fa-check response-item';
    }
  }

  responseClassMap(state: string): string {
    switch (state) {
      case 'OnGoing':
        return 'refresh';
      case 'Pending':
      case 'WAITING_FOR_VALIDATION':
        return 'refresh';
      case 'Refused':
        return 'times';
      case 'Obsolete':
        return 'ban';
      case 'Waiting':
        return 'ban';
      case 'Validated':
        return 'check';
      case 'Finished':
        return 'check';
      case 'Skipped':
        return 'check';
    }
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.DOCUMENT_UPLOAD_STABLE)
      .subscribe();
  }

  get filtredTableColumns() {
    return this.tableColumns.filter((d) => {
      return !d.toggledInvisible;
    });
  }

  openGoogleImportWindow() {
    const windowConf = {
      ...SMALL,
      title: 'Import file from Google Drive',
      tutoInfo: INTRO_CONFIG_EXTERNAL_SERVICES.googleDriveImport,
    };

    this.windowService
      .openWindowDeprecated(
        GoogleDriveImportComponent,
        null,
        this.windowConfigService.createConfig(windowConf, 'Import file from Google Drive'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res: any) => {
          this.data.documents.push(...res);
        });
      });
  }
}

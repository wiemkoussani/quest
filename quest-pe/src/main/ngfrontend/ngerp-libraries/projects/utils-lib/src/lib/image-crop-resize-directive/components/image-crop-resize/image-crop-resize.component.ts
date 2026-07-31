import { Component, OnInit, Input, EventEmitter, Output, Inject } from '@angular/core';
import { FileUploader } from 'ng2-file-upload';
import { MessageService } from 'primeng/api';
import { HttpResponse } from '@angular/common/http';
import { CropImageDialogComponent } from '../crop-image-dialog/crop-image-dialog.component';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { UploadServiceInterface } from '../../../search-auto-complete/interfaces/upload-service-interface';
import { AppConstants } from '../../../config/AppConstants';
import { LARGE } from '../../../config/core.config';

@Component({
  selector: 'app-image-crop-resize',
  templateUrl: './image-crop-resize.component.html',
  styleUrls: ['./image-crop-resize.component.css'],
})
export class ImageCropResizeComponent implements OnInit {
  @Input() data: any;
  @Input() isReadOnly: boolean = false;
  @Input() images: any[] = [];
  @Input() croppedImage: any;
  @Input() imageType: string;
  @Output() imageReadyEvent: EventEmitter<any> = new EventEmitter();
  uploadUrl: string = `${AppConstants.BASE_URL}/files/upload`;
  uploader: FileUploader = new FileUploader({ url: this.uploadUrl });
  hasBaseDropZoneOver: boolean = false;
  imageChangedEvent: any = '';
  imageData: any;
  title: string = '';
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private messageService: MessageService,
    @Inject('UploadService') private uploadService: UploadServiceInterface,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {}

  ngOnInit() {
    this.data = { documents: [] };
    this.getImageTitle();
    this.images != null ? (this.images[0].title = this.title) : null;
  }

  getImageTitle() {
    this.title = !this.imageType
      ? 'Picture'
      : this.imageType === 'Picture'
      ? 'Picture'
      : this.imageType === 'Logo'
      ? 'Logo'
      : 'Business Card';
  }

  fileOverBase(e: any): void {
    this.hasBaseDropZoneOver = e;
  }

  async uploadFile() {
    let documentsCount: number = 0;
    let duplicateCount: number = 0;
    let duplicate: boolean = false;
    let fileTypeNotSupported: boolean = false;
    this.uploader.queue.map((file) => {
      if (!file.isUploaded) {
        documentsCount++;
        let exists: boolean = false;
        if (this.data.documents.length > 0) {
          this.data.documents.map((document) => {
            if (document.name == file.file.name) {
              exists = true;
              duplicate = true;
              duplicateCount++;
            }
          });
        }
        if (!exists) {
          console.log(file);
          this.uploadService.uploadFile(file._file).subscribe(
            (res) => {
              if (res instanceof HttpResponse) {
                this.data.documents = [res.body];
                file.isUploaded = true;
                this.insertCropComponent(res.body['id']);
              }
              console.log(this.data.documents);
            },
            (error1) => {
              if (error1.status == 406) {
                this.messageService.add({
                  key: 'notificationKey',
                  severity: 'error',
                  detail: 'Document(s) type is not supported',
                  summary: 'Error',
                });
                fileTypeNotSupported = true;
              } else {
                this.messageService.add({
                  key: 'notificationKey',
                  severity: 'error',
                  detail: 'Document maximum allowed size of 50 Mb was exceeded',
                  summary: 'Error',
                });
              }
              file.isUploaded = true;
            },
          );
        } else {
          let index = this.uploader.queue.findIndex((f) => f == file);
          this.uploader.queue.splice(index, 1);
          this.messageService.add({
            key: 'notificationKey',
            severity: 'error',
            detail: 'Document(s) Already Exists',
            summary: 'Error',
          });
        }
      }
    });
  }

  insertCropComponent(documentId: number) {
    let data = { documentId, title: this.title, changeEvent: this.imageChangedEvent };
    this.windowService
      .openWindowDeprecated(CropImageDialogComponent, data, this.windowConfigService.createConfig(LARGE, 'Crop Image'))
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.imageData = res;
          this.croppedImage = this.imageData.croppedImage;
          this.images = [
            { source: this.imageData.croppedImage, thumbnail: this.imageData.croppedImage, title: this.title },
          ];
          this.imageReadyEvent.emit(this.imageData);
        });
      });
  }

  deleteImage() {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this picture ?')
      .subscribe(() => {
        this.imageData = null;
        this.croppedImage = null;
        this.images = null;
        this.imageReadyEvent.emit(this.imageData);
      });
  }

  fileChangeEvent(event: any): void {
    this.imageChangedEvent = event;
  }
}

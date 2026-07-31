import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Output,
  ViewContainerRef,
} from '@angular/core';
import { UploadFileComponent } from '../components/upload-file/upload-file.component';

@Directive({
  selector: '[document-upload]',
  exportAs: 'DocumentUpload',
})
export class DocumentUploadDirective implements AfterContentInit {
  @Input() addDocumentRelated: boolean;
  @Output() onDocumentDelete = new EventEmitter<any>();
  data: any = { documents: '' };
  uploadComponent: any;
  private _documents: any[] = [];
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  @Output() onDocumentsChange: EventEmitter<any> = new EventEmitter();

  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    this.createUploadComponent();
  }

  @Input() set isFullDetailsGedMode(_isGedMode) {
    this.uploadComponent.isFullDetailsGedMode = _isGedMode;
  }

  @Input() set isMultiple(_isMultiple) {
    this.uploadComponent.isMultiple = _isMultiple;
  }

  @Input() set isFromChat(_isFromChat) {
    this.uploadComponent.isFromChat = _isFromChat;
  }

  @Input() set isFromCustomFields(_isFromCustomFields) {
    this.uploadComponent.isFromCustomFields = _isFromCustomFields;
  }

  @Input() set isSaveOnEdit(_isSaveOnEdit) {
    this.uploadComponent.isSaveOnEdit = _isSaveOnEdit;
  }

  @Input() set isReadOnly(_isReadOnly) {
    this.uploadComponent.isReadOnly = _isReadOnly;
  }

  @Input() set withPrivate(_withPrivate) {
    this.uploadComponent.withPrivate = _withPrivate;
  }

  @Input() set documents(_documents) {
    this._documents = _documents;
    this.data.documents = _documents;
    this.uploadComponent.data = this.data;
    if (_documents != null) this.uploadComponent.originalDocuments = [..._documents];
  }

  get documents(): any[] {
    return this._documents;
  }

  @Input() set img(_img) {
    this.data.img = _img;
    this.uploadComponent.data = this.data;
  }

  @Input() set profile(_profile) {
    this.data.profile = _profile;
    this.uploadComponent.data = this.data;
  }

  @Input() set image(_image) {
    this.data.image = _image;
    this.uploadComponent.data = this.data;
  }

  @Input() set isUpdateAllowed(_isUpdateAllowed) {
    this.uploadComponent.supportUpdateBtn = _isUpdateAllowed;
  }

  ngAfterContentInit(): void {
    this.uploadComponent.addDocumentRelated = this.addDocumentRelated;
  }

  createUploadComponent() {
    const uploadFactory = this.cfr.resolveComponentFactory(UploadFileComponent);
    const uploadComponentRef = this.container.createComponent(uploadFactory);
    this.uploadComponent = uploadComponentRef.instance;
    this.uploadComponent.onUploadFinished.subscribe(() => this.onUploadFinished.emit());
    this.uploadComponent.onDocumentsChange.subscribe(() => this.onDocumentsChange.emit());
    this.uploadComponent.onDocumentDelete.subscribe((deletedList) => {
      this.onDocumentDelete.emit(deletedList);
    });
  }
}

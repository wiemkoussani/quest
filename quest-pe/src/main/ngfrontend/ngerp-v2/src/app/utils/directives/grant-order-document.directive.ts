import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  NgModule,
  Output,
  ViewContainerRef,
} from '@angular/core';
import { GrantOrderUploadComponent } from 'src/app/grant-management/components/grant-order-upload/grant-order-upload.component';

@Directive({
  selector: '[grant-order-document-upload]',
  exportAs: 'GrantOrderDocumentUpload',
})
export class GrantOrderDocumentDirective implements AfterContentInit {
  @Output() onDocumentDelete = new EventEmitter<any>();
  data: any = { documents: '', datas: '' };
  uploadComponent: GrantOrderUploadComponent;
  @Output() onUploadFinished: EventEmitter<any> = new EventEmitter();
  constructor(private container: ViewContainerRef, private cfr: ComponentFactoryResolver) {
    this.createUploadComponent();
  }

  ngAfterContentInit(): void {
    // this.uploadComponent.fundRelated = this.fundRelated;
  }

  createUploadComponent() {
    const uploadFactory = this.cfr.resolveComponentFactory(GrantOrderUploadComponent);
    const uploadComponentRef = this.container.createComponent(uploadFactory);
    this.uploadComponent = uploadComponentRef.instance;
    // uploadComponentRef.instance.onUploadFinished.subscribe(() => this.onUploadFinished.emit());
    // // this.uploadComponent.fundRelated = this.fundRelated;
    // this.uploadComponent.onDocumentDelete.subscribe((deletedList)=>{
    //     this.onDocumentDelete.emit(deletedList);
    // });
  }
  @Input() set documents(_documents) {
    this.data.documents = _documents;
    this.uploadComponent.data = this.data;
    if (_documents != null) this.uploadComponent.originalDocuments = [..._documents];
  }
  @Input() set datas(_datas) {
    this.data.datas = _datas;
    this.uploadComponent.data = this.data;
    if (_datas != null) this.uploadComponent.originalDocuments = [..._datas];
  }
}
@NgModule({
  declarations: [GrantOrderDocumentDirective],
  exports: [GrantOrderDocumentDirective],
})
export class GrantOrderDocumentDirectiveModule {}

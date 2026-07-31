import { Component, OnInit, Output, Input, EventEmitter, ElementRef, Renderer2 } from '@angular/core';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { Document, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';

import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { DocumentHistoryService } from '../../services/document-history.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-document-history',
  templateUrl: './add-document-history.component.html',
  styleUrls: ['./add-document-history.component.css'],
})
export class AddDocumentHistoryComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @Input() data;
  document: Document;
  africinvestEntity: any;
  company: any;

  droppedFiles: any[] = [];
  selectedCategories: any[] = [];
  isEditDocumentMode: boolean = false;
  labelFileExtension: string;

  isSubmitted: boolean = false;

  constructor(
    private documentHistoryService: DocumentHistoryService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.document = new Document();
  }

  ngOnInit() {
    console.log(this.data);

    this.africinvestEntity = this.data.company;
    this.company = this.data.company;
    if (this.data.document != null) {
      this.document = this.data.document;
      this.isEditDocumentMode = true;
      this.labelFileExtension = AddDocumentHistoryComponent.getLabelFileExtension(this.document.name);
    }
  }

  static getLabelFileExtension(fullFilename: string): string {
    const arr = fullFilename.split('.');
    return arr[arr.length - 1];
  }

  validSave() {
    return (
      ((!this.isEditDocumentMode && this.droppedFiles.length != 0) ||
        (this.isEditDocumentMode && this.document.name.length != 0)) &&
      !isNil(this.document.docDate)
    );
  }
  save(invalidForm: boolean) {
    console.log('hello save');
    this.isSubmitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }

    if (!this.isEditDocumentMode) {
      this.droppedFiles.forEach((element, index, arr) => {
        this.document = this.setDocumentData(element, this.document);
        console.log(this.document);

        (this.data.isShareholderDocument
          ? this.documentHistoryService.saveShareholderDocument(this.document, this.company.id)
          : this.documentHistoryService.saveAffiliateDocument(this.document, this.company.id)
        ).subscribe((res) => {
          console.log(res);
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.DOCUMENT,
          );
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
      });
    } else {
      console.log('document edit mode ==>', this.document);
      console.log('isSharholder =>', this.data.isShareholderDocument);
      (this.data.isShareholderDocument
        ? this.documentHistoryService.saveShareholderDocument(this.document, this.company.id)
        : this.documentHistoryService.saveAffiliateDocument(this.document, this.company.id)
      ).subscribe((res) => {
        console.log(res);
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Edit,
          EntityEnum.DOCUMENT,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  getFileName(filename: string): string {
    return filename.split('.')[0];
  }
  updateDocumentName($event) {
    console.log('update  documentname ==>', event);
    this.document.name = `${$event}.${this.document.name.split('.').slice(1).join('.')}`;
  }
  stripHtmlTag(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }

  setDocumentData(element: any, doc?: Document): Document {
    let document: Document = doc == null ? new Document() : { ...doc };
    document.id = element.id;
    document.name = element.name;
    document.documentName = element.documentName;
    document.description = element.description;
    if (this.africinvestEntity != null) {
      document.africInvestEntityDto = { id: this.africinvestEntity.id };
    }
    document.categories = element.categories;
    document.relatedTo = element.relatedTo;
    document.year = element.year;
    document.categories = element.categories;
    //expiry
    document.expireDate = element.expireDate;
    document.notifyMe = element.notifyMe;
    document.years = element.years;
    document.months = element.months;
    document.weeks = element.weeks;
    document.days = element.days;
    document.documentSource = element.documentSource;
    return document;
  }
  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.droppedFiles.forEach((file) => {
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        file.relatedTo = [];
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}

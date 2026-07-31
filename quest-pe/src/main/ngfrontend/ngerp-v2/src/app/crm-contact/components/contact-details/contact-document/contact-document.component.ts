import {
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { DocumentsListComponent } from '../../../../documents/components/documents-list/documents-list.component';
import { DocumentsService } from '../../../../documents/services/documents.service';
import { ContactService } from '../../../services/contact.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { DocumentLinkedToEnum } from 'models-lib';

@Component({
  selector: 'app-contact-document',
  templateUrl: './contact-document.component.html',
  styleUrls: ['./contact-document.component.css'],
})
export class ContactDocumentComponent implements OnInit {
  data: any;
  africinvestEntity: any;
  @ViewChild('DocumentsContainer', { read: ViewContainerRef }) documentContainer: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  constructor(
    private moduleLoadService: ModuleLoadService,
    private documentsService: DocumentsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {}

  ngOnInit() {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const docListFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const docListComponent = docListFactory.create(this.documentContainer.parentInjector);
      docListComponent.instance.africinvestEntity = this.africinvestEntity;
      docListComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.CONTACT];
      docListComponent.instance.readOnly = this.data.readOnly;
      docListComponent.instance.data = this.data;
      this.documentContainer.insert(docListComponent.hostView);
    });
  }
}

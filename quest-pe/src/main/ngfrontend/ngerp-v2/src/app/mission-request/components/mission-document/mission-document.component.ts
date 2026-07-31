import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { DocumentsListComponent } from 'src/app/documents/components/documents-list/documents-list.component';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { AuditComponent } from 'utils-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { DocumentLinkedToEnum } from 'models-lib';

@Component({
  selector: 'app-mission-document',
  templateUrl: './mission-document.component.html',
  styleUrls: ['./mission-document.component.css'],
})
export class MissionDocumentComponent extends AuditComponent implements OnInit {
  validation: any;
  africinvestEntity: any;
  @ViewChild('DocumentsContainer', { read: ViewContainerRef }) documentContainer: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  constructor(
    private moduleLoadService: ModuleLoadService,
    private documentsService: DocumentsService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const docListFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const docListComponent = docListFactory.create(this.documentContainer.parentInjector);
      docListComponent.instance.africinvestEntity = this.africinvestEntity;
      docListComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.MISSION];
      docListComponent.instance.readOnly = this.data.readOnly;

      docListComponent.instance.data = { ...this.data };
      this.documentContainer.insert(docListComponent.hostView);
    });
  }
}

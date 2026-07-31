import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { DocumentsListComponent } from 'src/app/documents/components/documents-list/documents-list.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { DocumentLinkedToEnum } from 'models-lib';
import { noop } from 'rxjs';

@Component({
  selector: 'app-grant-documents',
  templateUrl: './grant-documents.component.html',
  styleUrls: ['./grant-documents.component.css'],
})
export class GrantDocumentsComponent implements OnInit {
  @Input() data: any;
  @Input() validation: any;
  @Output() closeEvent = new EventEmitter();

  @ViewChild('DocumentsContainer', { read: ViewContainerRef }) documentContainer: ViewContainerRef;

  africinvestEntity: any;

  constructor(private moduleLoadService: ModuleLoadService) {}

  ngOnInit(): void {
    this.loadDocumentsComponent();
  }

  loadDocumentsComponent() {
    this.moduleLoadService.loadModule(DocumentsListComponent).then(() => {
      const docListFactory = this.moduleLoadService.cfr.resolveComponentFactory(DocumentsListComponent);
      const docListComponent = docListFactory.create(this.documentContainer.parentInjector);
      docListComponent.instance.africinvestEntity = this.africinvestEntity;
      docListComponent.instance.documentLinkedToEnums = this.isInfrastructureExpensesGrant()
        ? [DocumentLinkedToEnum.GRANT, DocumentLinkedToEnum.INFRASTRUCTURE_EXPENSES_GRANT]
        : [DocumentLinkedToEnum.GRANT];
      docListComponent.instance.readOnly = this.data.readOnly;
      docListComponent.instance.data = { ...this.data };
      docListComponent.instance.documentLinkedToEnums = [DocumentLinkedToEnum.GRANT];
      this.documentContainer.insert(docListComponent.hostView);
    });
  }

  isInfrastructureExpensesGrant() {
    return this.data.benefitName === 'INFRASTRUCTURE_EXPENSES';
  }
}

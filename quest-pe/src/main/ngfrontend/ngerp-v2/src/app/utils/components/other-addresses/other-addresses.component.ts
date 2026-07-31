import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';

import { AuditComponent, SMALL } from 'utils-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  STableConfig,
  TableColumn,
  WindowDisplayConfiguration,
} from 'models-lib';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { AddOtherDetailsComponent } from 'src/app/crm-contact/components/add-other-details/add-other-details.component';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { TableColumnOtherAddressService } from '../../services/table-column-other-address.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-other-addresses',
  templateUrl: './other-addresses.component.html',
  styleUrls: ['./other-addresses.component.css'],
})
export class OtherAddressesComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  addresses: any[] = [];
  isAddress = true;
  isEmail = false;
  isPhone = false;
  phones: any[] = [];
  emails: any[] = [];
  contactInfo!: any;
  windowDisplayConfig: WindowDisplayConfiguration;
  tableColumns: TableColumn[] = TableColumnOtherAddressService.getTableColumnOtherAddress();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includeSort: true,
    isNoRecordsVisible: false,
    includePagination: false,
    isSearchEnabled: false,
  };

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private contactService: ContactService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit(): void {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.OTHER_DETAILS_STABLE,
      this.tableColumns,
    );
    this.data.label = 'Address';
    if (this.data != undefined) {
      this.addresses = this.data.otherAddresses;
    }
  }

  add() {
    let window: any;
    const data = {
      info: this.contactInfo,
      label: this.data.label,
    };
    this.windowService
      .openWindow(AddOtherDetailsComponent, data, this.windowConfigService.createConfig(SMALL, this.data.label))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          console.log(res.info);
          window.close();
          if (res.label == 'Phone') this.phones.push(res.info);
          else if (res.label == 'Email') this.emails.push(res.info);
          if (res.label == 'Address') {
            this.addresses.push(res.info);
          }
        });
      });
  }

  edit(info) {
    let window: any;
    const data = {
      info,
      label: this.data.label,
    };
    this.windowService
      .openWindow(
        AddOtherDetailsComponent,
        data,
        this.windowConfigService.createConfig(SMALL, `Edit ${this.data.label}`),
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          console.log(res.info);
          window.close();
          this.refresh(res);
        });
      });
  }

  viewHistory(info?) {
    let title = 'Revisions';
    let data = { entity: info, label: this.data.label };
    data['entityName'] = EntityAuditEnum.ADDRESS;
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  refresh(other?) {
    let index = this.addresses.findIndex((c) => c.id == other.info.id);
    this.addresses[index] = other.info;
  }

  cancel() {
    this.closeEvent.emit();
  }

  remove(address) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this address ?').subscribe(() => {
      this.addresses.splice(this.addresses.indexOf(address), 1);
    });
  }

  save() {
    let otherDetailsToSave = {
      addresses: this.addresses,
    };
    this.dataChangeEvent.emit(otherDetailsToSave);
  }
  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.OTHER_DETAILS_STABLE)
      .subscribe();
  }
}

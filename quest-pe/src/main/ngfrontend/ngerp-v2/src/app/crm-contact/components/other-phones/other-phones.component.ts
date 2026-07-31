import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { NotificationStatusEnum, EntityAuditEnum, ContactInfo } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-other-phones',
  templateUrl: './other-phones.component.html',
  styleUrls: ['./other-phones.component.css'],
})
export class OtherPhonesComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  phones = [];
  private contactInfo: any;
  deletedPhones: any[] = [];
  phoneTypes: any[] = [];
  submitted: boolean = false;

  constructor(
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    if (this.data != undefined) {
      this.phones = this.data.otherPhones;
      this.phoneTypes = this.data.phoneTypes;
    }
  }

  /*edit(info, index) {
    let window: any;
    const data = {
      info: info,
      label: "Phone",
    };
    this.windowService
      .openWindow(
        AddOtherDetailsComponent,
        data,
        this.windowConfigService.createConfig(SMALL, "Edit " + this.data.label)
      )
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          window.close();
          if (res.label == "Phone") this.phones[index] = res.info;
        });
      });
  }*/

  remove(phone) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this phone number ?')
      .subscribe(() => {
        this.phones.splice(this.phones.indexOf(phone), 1);
        this.deletedPhones.push(phone.id);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Phone deleted",',
          'Success',
        );
      });
  }
  refresh(other?) {
    let index = this.phones.findIndex((c) => c.id == other.info.id);
    this.phones[index] = other.info;
  }
  cancel() {
    this.closeEvent.emit();
  }

  viewHistory(info?) {
    let title = 'Revisions';
    let data = { entity: info, label: this.data.label };
    data['entityName'] = EntityAuditEnum.PHONE;
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  add() {
    this.phones.push(new ContactInfo('PHONE'));
  }
  save() {
    this.submitted = true;
    for (let phone of this.phones) {
      if (isNil(phone.value) || phone.value === '' || phone.value.trim() === '') return;
    }
    let otherDetailsToSave = {
      phones: this.phones,
      deletedPhone: this.deletedPhones,
    };
    this.dataChangeEvent.emit(otherDetailsToSave);
  }
}

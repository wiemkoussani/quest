import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { ContactService } from '../../services/contact.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { Address, WindowDisplayConfiguration, NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-other-addresses',
  templateUrl: './other-addresses.component.html',
  styleUrls: ['./other-addresses.component.css'],
})
export class OtherAddressesComponent extends AuditComponent implements OnInit {
  @Input() data: any;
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
  submitted: boolean = false;
  addressTypes: any[] = [];
  countriesName: any[] = [];

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private contactService: ContactService,
    private globalMessageService: GlobalMessageService,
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
    this.data.label = 'Address';
    if (this.data != undefined) {
      this.addresses = this.data.otherAddresses;
      this.addressTypes = this.data.addressTypes;
      this.countriesName = this.data.countriesName;
    }
  }

  add() {
    this.addresses.push(new Address());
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
      this.contactService.deleteAddress(address.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Address deleted",',
          'Success',
        );
      });
    });
  }

  save() {
    this.submitted = true;
    console.log(this.addresses);
    for (let address of this.addresses) {
      if (isNil(address.address) || address.address === '' || address.address.trim() === '') return;
    }
    let otherDetailsToSave = {
      addresses: this.addresses,
    };
    this.dataChangeEvent.emit(otherDetailsToSave);
  }

  compareThings(o1: any, o2: any): boolean {
    return o1 && o2 && o1.id === o2.id;
  }

  compareCountries = (o1: any, o2: any): boolean => {
    return o1 && o2 && String(o1.id) === String(o2.id);
  };
}

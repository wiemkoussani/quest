import { Component, OnInit, Output, Input, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { Affiliate } from 'src/app/shareholders-and-governance/models/affiliate';
import { SearchService } from 'src/app/utils/services/search.service';
import { WindowService, WindowConfigService, INTRO_CONFIG_CONTACT, INTRO_CONFIG_COMPANY } from 'window-lib';
import { ShareholderService } from 'src/app/shareholders-and-governance/services/shareholder.service';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { AddCompanyComponent } from 'src/app/utils/components/add-company/add-company.component';
import { SUMMARIZED_CONTACT_CONFIG } from 'src/app/utils/components/add-summarized-contact/summarized-contact.config';
import { ADD_COMPANY_CONFIG } from 'src/app/utils/components/add-company/company.config';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';

@Component({
  selector: 'app-add-affiliate',
  templateUrl: './add-affiliate.component.html',
  styleUrls: ['./add-affiliate.component.css'],
})
export class AddAffiliateComponent extends AuditComponent implements OnInit {
  @Output() valueChange = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  @Input() data;
  affiliate: Affiliate;

  hold: number;
  emptyHold: boolean = false;

  editMode: boolean = false;

  boardRepresentatives: any[];
  dealId: number;

  submitted: boolean;
  companyId: number;
  componentName: any;
  windowDisplayConfig: WindowDisplayConfiguration;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.USER,
  ];

  constructor(
    private translateService: TranslateService,
    public searchService: SearchService,
    private shareholderService: ShareholderService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private permissionService: PermissionService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.dealId = this.data.deal != null ? this.data.deal.id : null;
    this.companyId = this.data.company != null ? this.data.company.id : null;
    this.affiliate = this.data.affiliate;

    this.shareholderService.getAffiliateParameters().subscribe((res) => {
      this.boardRepresentatives = res['boardMembers'];
    });

    if (this.affiliate != null) {
      this.editMode = true;
      this.hold = this.affiliate.hold != null ? this.affiliate.hold : 0;
    } else {
      this.editMode = false;
      this.affiliate = new Affiliate();
      this.affiliate.hold = 0;
      this.hold = 0;
    }
  }

  clearItem(field: string) {
    switch (field) {
      case 'Name': {
        this.affiliate.name = null;
        break;
      }
      case 'BoardRepresentatives': {
        this.affiliate.boardRepresentatives = null;
        break;
      }
      case 'Hold': {
        this.hold = 0;
        break;
      }
      case 'Activity': {
        this.affiliate.activity = null;
        break;
      }
      default: {
        break;
      }
    }
  }

  validSave(): boolean {
    return (
      !isNil(this.affiliate.name) &&
      !isNil(this.affiliate.activity) &&
      this.affiliate.activity.length > 0 &&
      !isNil(this.affiliate.hold) &&
      this.affiliate.hold <= 100
    );
  }
  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (this.dealId != null) {
      this.shareholderService.saveCompanyDealAffiliate(this.dealId, this.affiliate).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.shareholderService.saveCompanyAffiliate(this.companyId, this.affiliate).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  addContact() {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
      )
      .then((contactWindow) => {
        contactWindow.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
          this.affiliate.name = entry;
        });
      });
  }

  addOtherCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((otherCompanyWindow) => {
        otherCompanyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.affiliate.name = entry;
        });
      });
  }

  cancel() {
    this.closeEvent.emit();
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}

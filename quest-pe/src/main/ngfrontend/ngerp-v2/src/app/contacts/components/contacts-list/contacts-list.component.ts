import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  Input,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Table } from 'primeng/table';
import { ContactDTO } from 'src/app/contacts/models/contact-dto';
import { Contact } from 'src/app/contacts/models/contact';
import { ContactsService } from 'src/app/contacts/services/contacts.service';
import { ContactDialogComponent } from '../contact-dialog/contact-dialog.component';
import { isNil, isUndefined } from 'lodash';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { CONTACTS_CONFIG } from '../../contacts-config';
import { AuditComponent, FilterService } from 'utils-lib';
import { noop, Observable } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { AuditsService } from '../../../utils/services/audits.service';
import { EntityAuditEnum, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-contacts-list',
  templateUrl: './contacts-list.component.html',
  styleUrls: ['./contacts-list.component.css'],
})
export class ContactsListComponent extends AuditComponent implements OnInit {
  @Input() fund: any;
  @Input() fundRelated: boolean = false;
  @Input() investor: any;
  @Input() investorRelated: boolean = false;
  @Input() hasUpdateAccess: boolean = false;
  @ViewChild('ContactsTable', { static: false }) table: Table;
  @ViewChild('ContactDialog', { read: ViewContainerRef, static: true }) contactDialogContainer: ViewContainerRef;
  data: any;
  contacts: ContactDTO[];
  contact: Contact = new Contact();
  componentLoaded: boolean = false;
  nbOfRows: number = 20;
  totalRecords: number;
  filterWord: string;
  componentName: any;
  revisionId: number;
  fundContactFilterFields: any[] = [
    'investorName',
    'fundRaisingF',
    'acMemberF',
    'proxyAcMemberF',
    'signatoryF',
    'monitoringF',
    'administrationF',
    'capitalCallsF',
    'legalF',
  ];
  investorContactFilterFields: any[] = [
    'fund.name',
    'fundRaisingF',
    'acMemberF',
    'proxyAcMemberF',
    'signatoryF',
    'monitoringF',
    'administrationF',
    'capitalCallsF',
    'legalF',
  ];

  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private contactsService: ContactsService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private auditService: AuditsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
    this.contacts = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    console.log(this.data);
    this.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
    this.loadContacts();
  }

  addContact() {
    let windowConf = { ...CONTACTS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editContact;
    this.contact = new Contact();
    if (this.fundRelated) {
      this.contact.fund = this.fund;
    }
    if (this.investorRelated) {
      this.contact.investor = this.investor;
    }
    let data: any = { ...this.data };
    data.contact = this.contact;
    data.fundRelated = this.fundRelated;
    data.investorRelated = this.investorRelated;
    this.windowService
      .openWindowDeprecated(
        ContactDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
      )
      .then((contactWindow) => {
        contactWindow.onDataChange.subscribe(() => {
          this.loadContacts();
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.CONTACT,
          );
        });
      });
  }

  loadContacts() {
    this.contacts = [];
    if (this.fundRelated) {
      this.getFundRelatedContactPage(this.fund.id, this.data.revisionId, 1).subscribe((res) => {
        res['results'].map((contact) => {
          let contct: ContactDTO = new ContactDTO();
          contct.convertToDTO(contact);
          console.log(contct);
          this.contacts.push(contct);
        });
        this.componentLoaded = true;
        if (!isUndefined(this.table)) {
          this.table.first = 0;
        }
        this.totalRecords = res.count;
      });
    } else if (!isNil(this.data) && !isNil(this.data.isDeleted)) {
      this.contactsService.getDeletedFundContactsPage(this.fund.id, this.data.revisionId, 1).subscribe((res) => {
        res['results'].map((contact) => {
          let contct: ContactDTO = new ContactDTO();
          contct.convertToDTO(contact);
          this.contacts.push(contct);
        });
        this.componentLoaded = true;
        if (!isUndefined(this.table)) {
          this.table.first = 0;
        }
        this.totalRecords = res.count;
      });
    }
    if (this.investorRelated) {
      this.getFundContactsByInvestorId(this.investor.id, this.data.revisionId).subscribe((res) => {
        this.getContactsResult(res);
      });
    } else if (this.data.isInvestorVehicle) {
      console.log(this.data);
      this.getFundContactsByInvestorVehicleId(this.data.id, this.data.revisionId).subscribe((res) => {
        this.getContactsResult(res);
      });
    }
  }

  private getContactsResult(res) {
    res['results'].map((contact) => {
      let contct: ContactDTO = new ContactDTO();
      contct.convertToDTO(contact);
      this.contacts.push(contct);
    });
    this.componentLoaded = true;
    if (!isUndefined(this.table)) {
      this.table.first = 0;
    }
    this.totalRecords = res.count;
  }

  getFundContactsByInvestorId(investorId, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactsService.getFundContactsByInvestorId(investorId);
    }
    return this.contactsService.getFundContactsByInvestorIdAtSpecificRevision(investorId, revisionId);
  }

  getFundContactsByInvestorVehicleId(investorVehicleId, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactsService.getFundContactsByInvestorVehicleId(investorVehicleId);
    }
    return this.contactsService.getFundContactsByInvestorVehicleIdAtSpecificRevision(investorVehicleId, revisionId);
  }
  getFundRelatedContactPage(id: number, revisionId: number, page: number): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactsService.getContactsPage(id, page);
    }
    return this.contactsService.getContactsPageAtSpecificRevision(id, revisionId, page);
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.contacts;
      this.table.totalRecords = this.totalRecords;
    }
    if (this.fundRelated) {
      this.getFundRelatedContactPage(this.fund.id, this.data.revisionId, event.first / this.nbOfRows + 1).subscribe(
        (res) => {
          this.setPage(res['results']);
        },
      );
    }
    if (this.investorRelated) {
      this.contactsService
        .getFundContactsByInvestorId(this.investor.id, this.nbOfRows, event.first / this.nbOfRows + 1)
        .subscribe((res) => {
          this.setPage(res['results']);
        });
    }
  }

  setPage(data) {
    this.contacts = [];
    data.map((contact) => {
      let contct: ContactDTO = new ContactDTO();
      contct.convertToDTO(contact);
      this.contacts.push(contct);
    });
  }

  createContactDisplayFields(contact) {
    contact.fundRaising.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.fundRaising.push(aux);
    });
    contact.acMember.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.acMember.push(aux);
    });
    contact.proxyAcMember.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.proxyAcMember.push(aux);
    });
    contact.signatory.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.signatory.push(aux);
    });
    contact.monitoring.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.monitoring.push(aux);
    });
    contact.administration.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.administration.push(aux);
    });
    contact.capitalCalls.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.capitalCalls.push(aux);
    });
    contact.legal.map((cntct) => {
      let aux: any = cntct;
      aux.displayName = `${cntct.firstName} ${cntct.lastName}`;
      this.contact.legal.push(aux);
    });
  }

  editContact(contact: ContactDTO) {
    let windowConf = { ...CONTACTS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editContact;
    this.contact = new Contact();
    this.contact.id = contact.id;
    this.contact.investor = contact.investor;
    this.contact.investorVehicle = contact.investorVehicle;
    this.contact.fund = contact.fund;
    this.createContactDisplayFields(contact);
    let data: any = {};
    data.contact = this.contact;
    data.fundRelated = this.fundRelated;
    data.investorRelated = this.investorRelated;
    data.isInvestorVehicle = this.data.isInvestorVehicle;
    data.investorVehicle = contact.investorVehicle;

    console.log(data);
    this.windowService
      .openWindowDeprecated(
        ContactDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_CONTACT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.loadContacts();
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.CONTACT,
          );
        });
      });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateContacts: any[] = this.table.first != 0 ? this.contacts.slice(0, this.table.first) : [];
      let page: any[] = this.contacts.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(
        page,
        this.fundRelated ? this.fundContactFilterFields : this.investorContactFilterFields,
        this.filterWord,
      );
      filteredObjects.map((entry) => {
        duplicateContacts.push(entry);
      });
      this.table.value = duplicateContacts;
      this.table.totalRecords = this.totalRecords;
    } else {
      this.table.value = this.contacts;
      this.table.totalRecords = this.totalRecords;
    }
  }

  editDblClickEventHandler(contact: ContactDTO) {
    this.hasUpdateOperationAccess() ? this.editContact(contact) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  viewHistory(entity?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity, entityName: EntityAuditEnum.FUNDCONTACT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  removeContact(index: number) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this contact ?')
      .subscribe(() => {
        this.contactsService.deleteContact(this.contacts[index].id).subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.CONTACT,
          );
          this.contacts.splice(index, 1);
        });
      });
  }
}

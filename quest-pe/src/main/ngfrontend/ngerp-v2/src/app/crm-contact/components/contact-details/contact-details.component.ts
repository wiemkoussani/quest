import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Contact, CustomModuleFormDetails, CustomSectionDetails, AfricinvestEntity } from 'models-lib';
import { DynamicWindowComponent, WindowService } from 'window-lib';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { ContactService } from '../../services/contact.service';
import { AddContactComponent } from '../add-contact/add-contact.component';
import { ContactDocumentComponent } from './contact-document/contact-document.component';
import { ContactActivitiesComponent } from './contact-activities/contact-activities.component';
import { TranslateService } from '@ngx-translate/core';
import { KycDetailsComponent } from '../kyc-details/kyc-details.component';
import { ContactLinksComponentComponent } from './contact-links-component/contact-links-component.component';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AlertsComponent } from 'src/app/alerts/components/alerts/alerts.component';
import { AuditComponent } from 'utils-lib';
import { BidirectionalRelationsListComponent } from '../../../bidirectional-relations/components/bidirectional-relations-list/bidirectional-relations-list.component';
import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { ContactGrantsDetailsComponent } from '../contact-grants/contact-grants-details/contact-grants-details.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { AccessRightsService } from '../../../access-rights/services/access-rights.service';
import { Observable } from 'rxjs';
import { ContactOverviewComponent } from '../contact-overview/contact-overview.component';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';
import { CustomDynamicSectionComponent } from 'form-builder-lib';
import { ActivityFollowUpListComponent } from 'src/app/follow-up/components/follow-up-list/follow-up-list.component';
import { SearchService } from 'src/app/utils/services/search.service';
import { DocumentsService } from 'src/app/documents/services/documents.service';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';

@Component({
  selector: 'app-contact-details',
  templateUrl: './contact-details.component.html',
  styleUrls: ['./contact-details.component.css'],
})
export class ContactDetailsComponent extends AuditComponent implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @Input() reference: DynamicWindowComponent;
  @Input() data: any;
  @Output() close: EventEmitter<any> = new EventEmitter();
  CONTACT_DETAILS_SIDEBAR_SECTIONS: any;
  translateData: any;
  grantTranslateData: any;
  contact: Contact = new Contact();
  items: MenuItem[] = [];
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  customFormModuleDetails: CustomModuleFormDetails;
  relatedTo: any;
  documentSources: any[] = [];
  constructor(
    private featureToggleService: FeatureToggleService,
    private formBuilderService: FormBuilderService,
    public searchService: SearchService,
    public documentService: DocumentsService,
    private contactService?: ContactService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private windowService?: WindowService,
    private translateService?: TranslateService,
    private moduleLoadService?: ModuleLoadService,
    sharedService?: SharedAuditService,
    private accessRightService?: AccessRightsService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('CONTACTS').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('GRANT').subscribe((res) => {
      this.grantTranslateData = res;
    });
  }

  async ngOnInit() {
    await this.initRelatedTo();
    await this.getContactDocumentSources();
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('CONTACT')
      .toPromise();

    await this.loadRightAccessConfiguration();
  }
  initRelatedTo() {
    let ids = [];
    if (this.data) ids.push(this.data.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  getContactDocumentSources() {
    let sourceRelated = new DocumentSourceDto('CONTACT', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      console.log(res);
      this.documentSources = res;
    });
  }
  async loadRightAccessConfiguration() {
    const hasValidIds = this.data?.id ?? this.data?.contact?.id;

    if (!hasValidIds) {
      await this.initializeContactSideBar();
      this.displayPrimaryComponent();
      return;
    }

    if (!this.data.viewSet) {
      const res = await this.getPrivilegeSets().toPromise();
      this.accessRightsViewSet = res.viewSet;
      this.accessRightsEditSet = res.editSet;
    } else {
      this.accessRightsViewSet = this.data.viewSet;
      this.accessRightsEditSet = this.data.editSet;
    }

    await this.initializeContactSideBar();
    this.displayPrimaryComponent();
  }

  getPrivilegeSets(): Observable<any> {
    let id = this.data?.id ?? this.data?.contact?.id;
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('contact', id);
  }

  async initializeContactSideBar() {
    this.CONTACT_DETAILS_SIDEBAR_SECTIONS = {
      OVERVIEW: new MenuItemConfig(
        '',
        this.translateData.NEW_PROFILE,
        false,
        this.isComponentVisible('CONTACT_PROFILE') && this.featureToggleService.isVisible('CONTACTS.NEW_PROFILE'),
        false,
        'pi pi-user',
        () => this.createOverviewComponent(),
        [],
        null,
        0,
        'CONTACTS.NEW_PROFILE',
      ),
      PROFILE: new MenuItemConfig(
        '',
        this.translateData.PROFILE,
        false,
        this.isComponentVisible('CONTACT_PROFILE') && this.featureToggleService.isVisible('CONTACTS.PROFILE'),
        false,
        'pi pi-user',
        () => this.createProfileComponent(),
        [],
        null,
        0,
      ),
      ACTIVITIES: new MenuItemConfig(
        '',
        this.translateData.CONTACTS_ITEMS.ACTIVITIES,
        false,
        this.isComponentVisible('CONTACT_ACTIVITIES') &&
          this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.ACTIVITIES'),
        this.data == null,
        'fa fa-list',
        () => this.createActivitiesComponent(),
        [],
        null,
        1,
        'CONTACTS.CONTACTS_ITEMS.ACTIVITIES',
      ),
      FOLLOWUPS: new MenuItemConfig(
        '',
        this.translateData.CONTACTS_ITEMS.CONTACT_FOLLOW_UP,
        false,
        this.isComponentVisible('CONTACT_FOLLOW_UP') &&
          this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP'),
        this.data == null,
        'pi pi-check-circle',
        () => this.createFollowUpComponent(),
        [],
        null,
        2,
        'CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP',
      ),

      ALERTS_AND_REMINDERS: new MenuItemConfig(
        '',
        this.translateData.CONTACTS_ITEMS.ALERTS_AND_REMINDERS,
        false,
        this.isComponentVisible('CONTACT_ALERTS') &&
          this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS'),
        this.data == null,
        'pi pi-flag',
        () => this.createAlertsComponent(),
        [],
        null,
        3,
        'CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS',
      ),
      DOCUMENTS: new MenuItemConfig(
        '',
        this.translateData.CONTACTS_ITEMS.DOCUMENTS,
        false,
        this.isComponentVisible('CONTACT_DOCUMENTS') &&
          this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.DOCUMENTS'),
        this.data == null,
        'pi pi-folder',
        () => this.createDocumentsComponent(),
        [],
        null,
        4,
        'CONTACTS.CONTACTS_ITEMS.DOCUMENTS',
      ),
      KYC: new MenuItemConfig(
        '',
        'KYC',
        false,
        this.isComponentVisible('CONTACT_KYC') && this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.KYC'),
        this.data == null,
        'fa fa-address-book-o',
        () => this.createKYCDetailsComponent(),
        [],
        null,
        5,
        'CONTACTS.CONTACTS_ITEMS.KYC',
      ),
      RELATIONS: new MenuItemConfig(
        '',
        this.translateData.CONTACTS_ITEMS.RELATIONS,
        false,
        this.isComponentVisible('CONTACT_RELATIONS') &&
          this.featureToggleService.isVisible('CONTACTS.CONTACTS_ITEMS.RELATIONS'),
        this.data == null,
        'fa fa-link',
        () => this.createRelationsComponent(),
        [],
        null,
        6,
        'CONTACTS.CONTACTS_ITEMS.RELATIONS',
      ),
      GRANT_INFO: new MenuItemConfig(
        '',
        this.grantTranslateData.GRANT_INFO,
        false,
        this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES'),
        this.data?.jobTitle?.value != 'Promoteur',
        'fa fa-euro',
        () => this.createContactGrantsComponent(),
        [],
        null,
        7,
        'GRANT.GRANT_INFO',
      ),
    };
    let menuItemsMap = new Map<string, MenuItemConfig>();
    Object.keys(this.CONTACT_DETAILS_SIDEBAR_SECTIONS).forEach((key) => {
      menuItemsMap.set(key, this.CONTACT_DETAILS_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...menuItemsMap.values()];
    this.addDynamicSections();
  }

  private addDynamicSections() {
    this.items = this.items.filter((item: MenuItemConfig) => item.visible);
    const sectionMap = new Map(
      this.customFormModuleDetails.customSections.map((section) => [section.visibilityKey, section.sectionOrder]),
    );
    for (let customSection of this.customFormModuleDetails.customSections) {
      if (customSection.isDynamicSection) {
        this.items.push(
          new MenuItemConfig(
            '',
            customSection.sectionName,
            false,
            this.isComponentVisible(customSection.sectionName),
            this.data == null,
            customSection.icon,
            () => this.createDynamicSectionComponent(customSection),
            [],
            null,
            customSection.sectionOrder,
          ),
        );
      }
    }
    this.items.forEach((item: MenuItemConfig) => {
      if (sectionMap.has(item.visibilityKey)) {
        item.order = sectionMap.get(item.visibilityKey)!;
      }
    });
    this.items.sort((a: MenuItemConfig, b: MenuItemConfig) => (a.order ?? 0) - (b.order ?? 0));
  }

  closeWindow() {
    this.closeEvent.emit();
    this.close.emit('close');
    this.reference.display = false;
    this.windowService.removeFromActiveWindow(this.reference);
  }

  createProfileComponent = () => {
    this.moduleLoadService.loadModule(AddContactComponent).then(() => {
      this.container.clear();
      const profileFactory = this.moduleLoadService.cfr.resolveComponentFactory(AddContactComponent);
      const profileComponentRef = this.container.createComponent(profileFactory);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'CONTACT_PROFILE');
      profileComponentRef.instance.data = data;
      profileComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      profileComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createOverviewComponent = () => {
    this.moduleLoadService.loadModule(ContactOverviewComponent).then(() => {
      this.container.clear();
      const overviewFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactOverviewComponent);
      const overviewComponentRef = this.container.createComponent(overviewFactory);
      let documentSource = this.documentService.findBySectionName(this.documentSources, 'CONTACTS.NEW_PROFILE');
      let data = { ...this.data, documentSource, relatedToEntity: this.relatedTo };
      this.setComponenentReadOnly(data, 'CONTACT_PROFILE');
      overviewComponentRef.instance.data = data;
      overviewComponentRef.instance.customSection = this.customFormModuleDetails.customSections.find(
        (section) => section.sectionName === 'CONTACTS.NEW_PROFILE' && section.isDynamicSection == false,
      );
      overviewComponentRef.instance.accessRightsViewSet = this.accessRightsViewSet;
      overviewComponentRef.instance.dataChangeEvent.subscribe((results) => {
        this.dataChangeEvent.emit(results);
      });
      if (isNil(this.data)) {
        overviewComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
      }
    });
  };
  createActivitiesComponent = () => {
    this.moduleLoadService.loadModule(ContactActivitiesComponent).then(() => {
      this.container.clear();
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactActivitiesComponent);
      const activitiesComponentRef = this.container.createComponent(activitiesFactory);
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'CONTACTS.CONTACTS_ITEMS.ACTIVITIES',
      );
      let data = { ...this.data, relatedToEntity: this.relatedTo, documentSource };
      this.setComponenentReadOnly(data, 'CONTACT_ACTIVITIES');
      activitiesComponentRef.instance.data = data;
      activitiesComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createAlertsComponent = () => {
    this.moduleLoadService.loadModule(AlertsComponent).then(() => {
      this.container.clear();
      const alertsFactory = this.moduleLoadService.cfr.resolveComponentFactory(AlertsComponent);
      const alertsComponentRef = this.container.createComponent(alertsFactory);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'CONTACT_ALERTS');
      alertsComponentRef.instance.data = { ...data, relatedTo: this.convertDataToAE() };
      alertsComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createRelationsComponent = () => {
    this.moduleLoadService.loadModule(BidirectionalRelationsListComponent).then(() => {
      this.container.clear();
      const relationListComponentComponentFactory = this.moduleLoadService.cfr.resolveComponentFactory(
        BidirectionalRelationsListComponent,
      );
      const relationListComponentComponentRef = this.container.createComponent(relationListComponentComponentFactory);
      let data = { ...this.data };
      this.setComponenentReadOnly(data, 'CONTACT_RELATIONS');
      relationListComponentComponentRef.instance.data = data;
      relationListComponentComponentRef.instance.entityId = this.data.id;
      relationListComponentComponentRef.instance.loadLinksMethod = this.contactService.getAllContactLinks(this.data.id);
      relationListComponentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };
  createDocumentsComponent = () => {
    this.container.clear();
    const documentsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactDocumentComponent);
    const documentComponentRef = this.container.createComponent(documentsFactory);
    let documentSource = this.documentService.findBySectionName(
      this.documentSources,
      'CONTACTS.CONTACTS_ITEMS.DOCUMENTS',
    );
    let data = { ...this.data, relatedToEntity: this.relatedTo, documentSource };
    this.setComponenentReadOnly(data, 'CONTACT_DOCUMENTS');
    documentComponentRef.instance.data = data;
    documentComponentRef.instance.africinvestEntity = this.data;
    documentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createKYCDetailsComponent = () => {
    this.container.clear();
    const kycDetailsFactory = this.moduleLoadService.cfr.resolveComponentFactory(KycDetailsComponent);
    const kycComponentRef = this.container.createComponent(kycDetailsFactory);
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'CONTACTS.CONTACTS_ITEMS.KYC');
    let data = { ...this.data, relatedToEntity: this.relatedTo, documentSource };
    this.setComponenentReadOnly(data, 'CONTACT_KYC');
    kycComponentRef.instance.data = data;
    kycComponentRef.instance.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'CONTACTS.CONTACTS_ITEMS.KYC' && section.isDynamicSection == false,
    );
    kycComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createContactLinksComponent = () => {
    this.container.clear();
    const ContactLinksFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactLinksComponentComponent);
    const ContactLinksComponentRef = this.container.createComponent(ContactLinksFactory);
    let data = { ...this.data };
    this.setComponenentReadOnly(data, 'CONTACT_LINKS');
    ContactLinksComponentRef.instance.data = data;
    ContactLinksComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createContactGrantsComponent = () => {
    this.container.clear();
    const gantsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactGrantsDetailsComponent);
    const contactGrantsComponentRef = this.container.createComponent(gantsFactory);
    contactGrantsComponentRef.instance.data = { ...this.data };
    contactGrantsComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createFollowUpComponent = () => {
    this.moduleLoadService.loadModule(ActivityFollowUpListComponent).then(() => {
      this.container.clear();
      let documentSource = this.documentService.findBySectionName(
        this.documentSources,
        'CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP',
      );
      let data = { ...this.data, relatedToEntity: this.relatedTo, documentSource };
      this.setComponenentReadOnly(data, 'CONTACT_FOLLOW_UP');
      const followUpFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityFollowUpListComponent);
      const followUpComponentRef = this.container.createComponent(followUpFactory);
      followUpComponentRef.instance.relatedTo = this.convertDataToAE();
      followUpComponentRef.instance.data = data;
      followUpComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
    });
  };

  setComponenentReadOnly(data, componentName) {
    if (!this.data?.readOnly) {
      data.audit = false;
      data.isReadOnlyAccessRights = this.isComponentReadOnly(componentName);
      data.field = 'contact';
    }
  }

  convertDataToAE(): AfricinvestEntity {
    console.log(this.data);
    let ae = new AfricinvestEntity();
    ae.id = this.data.id;
    ae.name = `${this.data.firstName} ${this.data.lastName}`;
    ae.subType = 'Contact';
    ae.type = 'CONTACT';
    ae.category = this.data.category;
    return ae;
  }

  isDisabled() {
    return this.data === null || this.data === undefined;
  }

  executeCommand(item: MenuItem) {
    if (!item.disabled && item.command !== undefined) {
      item.command(null);
    }
  }

  isComponentVisible(componentName: any): boolean {
    return this.data?.id != null || this.data?.contact?.id != null
      ? this.accessRightsViewSet.includes(componentName)
      : true;
  }

  isComponentReadOnly(componentName: any): boolean {
    return this.data?.id != null || this.data?.contact?.id != null
      ? !this.accessRightsEditSet.includes(componentName)
      : false;
  }

  displayPrimaryComponent() {
    this.executeFirstVisibleCommand(this.items);
  }

  executeFirstVisibleCommand(items: MenuItem[]): void {
    for (const item of items) {
      if (item.visible !== false) {
        if (item.command) {
          item.command({ originalEvent: null, item });
          return;
        }
        if (item.items?.length) {
          this.executeFirstVisibleCommand(item.items);
          return;
        }
      }
    }
  }

  private createDynamicSectionComponent(customSection: CustomSectionDetails) {
    this.container.clear();
    let data = { ...this.data, relatedToEntity: this.relatedTo };
    this.setComponenentReadOnly(data, customSection.sectionName);
    const customDynamicSectionFactory =
      this.moduleLoadService.cfr.resolveComponentFactory(CustomDynamicSectionComponent);
    const customDynamicSectionComponentRef = this.container.createComponent(customDynamicSectionFactory);
    customDynamicSectionComponentRef.instance.data = data;
    customDynamicSectionComponentRef.instance.customSection = customSection;
    customDynamicSectionComponentRef.instance.loadMethod = () =>
      this.getContactById(this.data.id, this.data.revisionId).toPromise();
  }

  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactById(id);
    }
    return this.contactService.getContactByIdAtSpecificRevision(id, revisionId);
  }
}

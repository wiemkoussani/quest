import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Investor } from 'models-lib';
import { ContactsListComponent } from '../../../../contacts/components/contacts-list/contacts-list.component';
import { ContactWindowComponent } from 'src/app/crm-contact/components/contact-window/contact-window.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { InvestorContactsTabs, InvestorDetailsTabs, InvestorFundsTabs } from '../../../models/InvestorEnum';
import { isNil } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'investor-contacts',
  templateUrl: './investor-contacts.component.html',
  styleUrls: ['./investor-contacts.component.css'],
})
export class InvestorContactsComponent extends AuditComponent implements OnInit {
  @ViewChild('allContacts', { read: ViewContainerRef, static: true }) allContactsContainerRef: ViewContainerRef;
  @ViewChild('relationPerFunds', { read: ViewContainerRef, static: true })
  relationPerFundContainerRef: ViewContainerRef;

  id: number;
  investor: Investor;
  allContactsComponent: ContactWindowComponent;
  tabConfigMap: Map<number, any> = new Map();
  hasUpdateAccess: boolean;
  headerStyleClass: any = '';

  constructor(
    private cfr: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    this.populateTabConfigMap();
    this.allContactsContainerRef.clear();
    this.relationPerFundContainerRef.clear();

    if (this.data.isInvestorVehicle || this.investor.investorEntityType == 'CONTACT') {
      this.headerStyleClass = 'hidden';
      this.createRelationComponent();
    } else {
      this.createContactsComponent();
    }
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(InvestorContactsTabs.ALL_CONTACTS, {
      injectionHandler: this.createContactsComponent,
      container: this.allContactsContainerRef,
    });

    this.tabConfigMap.set(InvestorContactsTabs.RELATION_PER_FUND, {
      injectionHandler: this.createRelationComponent,
      container: this.relationPerFundContainerRef,
    });
  }

  onTabChange(tab) {
    this.allContactsContainerRef.clear();
    this.relationPerFundContainerRef.clear();

    this.tabConfigMap.get(tab).injectionHandler();
  }
  createContactsComponent = () => {
    this.moduleLoadService.loadModule(ContactWindowComponent).then(() => {
      const contactsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactWindowComponent);
      const contactsComponentRef = this.allContactsContainerRef.createComponent(contactsFactory);
      let entity: any = { ...this.investor, name: this.investor.investorEntity.name };
      contactsComponentRef.instance.data = {
        ...this.investor,
        ...this.data,
        relatedComponent: 'investor',
        id: this.investor.id,
        entity,
        hasUpdateAccess: this.hasUpdateAccess,
      };
      contactsComponentRef.instance.isAddKeyContact = true;
      this.allContactsComponent = contactsComponentRef.instance;
    });
  };

  createRelationComponent = () => {
    this.moduleLoadService.loadModule(ContactsListComponent).then(() => {
      const relationFactory = this.moduleLoadService.cfr.resolveComponentFactory(ContactsListComponent);
      const relationComponentRef = this.relationPerFundContainerRef.createComponent(relationFactory);
      relationComponentRef.instance.investor = this.investor;
      relationComponentRef.instance.investorRelated = !this.data.isInvestorVehicle;
      relationComponentRef.instance.data = this.data;
      relationComponentRef.instance.hasUpdateAccess = this.hasUpdateAccess;
    });
  };
}

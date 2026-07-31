import { Component, OnInit, ViewChildren, QueryList, ViewContainerRef, ComponentRef, Injector } from '@angular/core';
import { ContactWindowComponent } from '../../../../../crm-contact/components/contact-window/contact-window.component';
import { ModuleLoadService } from '../../../../../utils/services/module-load.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { CashflowsService } from '../../../../../fund/services/cashflows.service';
import { KeyContactType } from './add-key-contact/add-key-contact.component';

@Component({
  selector: 'app-deal-key-contacts',
  templateUrl: './deal-key-contacts.component.html',
  styleUrls: ['./deal-key-contacts.component.css'],
})
export class DealKeyContactsComponent extends AuditComponent implements OnInit {
  @ViewChildren('tabHost', { read: ViewContainerRef })
  tabHosts!: QueryList<ViewContainerRef>;

  activeIndex = 0;
  private currentRef: ComponentRef<ContactWindowComponent> | null = null;

  constructor(
    private moduleLoadService: ModuleLoadService,
    private featureToggleService: FeatureToggleService,
    private cashflowsService: CashflowsService,
    sharedService: SharedAuditService,
    private injector: Injector,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    queueMicrotask(() => this.renderActiveTab());
  }

  onTabChange(event: any): void {
    this.activeIndex = event.index;
    setTimeout(() => this.renderActiveTab(), 0);
  }

  private async renderActiveTab(): Promise<void> {
    const hosts = this.tabHosts?.toArray() || [];
    if (!hosts.length) return;
    const host = hosts[this.activeIndex] ?? hosts[hosts.length - 1];
    if (!host) return;
    if (this.currentRef) {
      this.currentRef.destroy();
      this.currentRef = null;
    }
    host.clear();
    await this.moduleLoadService.loadModule(ContactWindowComponent);
    this.currentRef = host.createComponent(ContactWindowComponent, {
      injector: this.injector,
    });
    this.currentRef.instance.data = this.buildDataForTab(this.activeIndex);
    this.currentRef.instance.isAddKeyContact = true;
  }

  private buildDataForTab(index: number): any {
    const data = { ...this.data };
    switch (index) {
      case 0:
        data.employedByFilter = { id: this.data.entity.id, name: this.data.entity.name };
        data.mainContactsByCompaniesFilter = this.data.entity.id;
        data.keyContactType = null;
        break;

      case 1:
        data.employedByFilter = null;
        data.mainContactsByCompaniesFilter = this.data.entity.id;
        data.keyContactType = KeyContactType.MAIN_CONTACT;
        break;

      case 2:
        data.employedByFilter = { id: this.data.entity.id, name: this.data.entity.name };
        data.mainContactsByCompaniesFilter = null;
        data.keyContactType = KeyContactType.EMPLOYED_BY;
        break;
    }
    return data;
  }
}

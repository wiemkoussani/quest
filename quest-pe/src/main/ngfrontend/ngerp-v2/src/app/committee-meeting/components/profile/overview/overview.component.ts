import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  ElementRef,
  Renderer2,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { Window } from 'window-lib';
import { CommiteeDetailComponent } from '../commitee-detail/commitee-detail.component';
import { FollowUpListComponent } from '../follow-up-list/follow-up-list.component';
import { SignatureListComponent } from '../signature-list/signature-list.component';
import { PresenceFormListComponent } from '../presence-form-list/presence-form-list.component';
import { TranslateService } from '@ngx-translate/core';
import { MenuItemConfig } from '../../../../utils/models/menu-item-config';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { Observable } from 'rxjs';
import { AuditComponent } from 'utils-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { DocumentSourceDto } from 'src/app/documents/models/documentSourceDto';
import { DocumentsService } from 'src/app/documents/services/documents.service';

@Component({
  selector: 'app-overview',
  templateUrl: './overview.component.html',
  styleUrls: ['./overview.component.css'],
})
export class OverviewComponent extends AuditComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  LoadViewByIndexMap: Map<string, MenuItemConfig> = new Map<string, MenuItemConfig>();

  items: MenuItem[] = [];
  @ViewChild('menu', { read: ElementRef }) menu: ElementRef;
  accessRightsViewSet: any[] = [];
  accessRightsEditSet: any[] = [];
  translateData: any;
  documentSources: any[] = [];
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private translateService: TranslateService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    public documentService: DocumentsService,
    private accessRightService?: AccessRightsService,
  ) {
    super(sharedService);
    translateService.get('COMMITTEE').subscribe((res) => {
      this.translateData = res;
    });
  }

  async ngOnInit() {
    await this.getCommitteeDocumentSources();
    await this.loadAccessRightsConfig();
  }
  getCommitteeDocumentSources() {
    let sourceRelated = new DocumentSourceDto('COMMITTEE', null);
    this.documentService.getDocumentsSources(sourceRelated).subscribe((res) => {
      this.documentSources = res;
    });
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
  insertDetailsComponent = () => {
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'COMMITTEE.DETAILS');
    this.container.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CommiteeDetailComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = { committeeId: this.data.committeeId, ...this.data, documentSource };
    this.setComponenentReadOnly(data, 'COMMITTEE_PROFILE');
    component.instance.data = data;
    if (component.instance.dataChangeEvent) {
      component.instance.dataChangeEvent.subscribe((eventData: any) => {
        this.dataChangeEvent.emit();
      });
    }
    this.container.insert(component.hostView);
  };

  insertFollowUpComponent = () => {
    let documentSource = this.documentService.findBySectionName(this.documentSources, 'COMMITTEE.FOLLOW_UP');
    this.container.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(FollowUpListComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = { ...this.data, committeeId: this.data.committeeId, documentSource };
    this.setComponenentReadOnly(data, 'COMMITTEE_FOLLOW_UP');
    component.instance.data = data;
    this.container.insert(component.hostView);
  };

  insertSignatureComponent = () => {
    this.container.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(SignatureListComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = { ...this.data, committeeId: this.data.committeeId };
    this.setComponenentReadOnly(data, 'COMMITTEE_SIGNATURE');
    component.instance.data = data;
    this.container.insert(component.hostView);
  };

  insertPresenceFormComponent = () => {
    this.container.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(PresenceFormListComponent);
    const component = factory.create(this.container.parentInjector);
    let data: any = { ...this.data, committeeId: this.data.committeeId };
    this.setComponenentReadOnly(data, 'COMMITTEE_SIGNATURE');
    component.instance.data = data;
    this.container.insert(component.hostView);
  };

  async loadAccessRightsConfig() {
    let res = await this.getPrivilegeSets().toPromise();
    this.accessRightsViewSet = res.viewSet;
    this.accessRightsEditSet = res.editSet;
    this.populateSidebar();
    this.items[0].styleClass = 'selectedMenu';
    this.displayPrimaryComponent();
  }

  populateSidebar() {
    const COMMITTEE_SIDEBAR_SECTIONS = {
      PROFILE: new MenuItemConfig(
        'ProfileTab',
        this.translateData.DETAILS,
        true,
        this.isComponentVisible('COMMITTEE_PROFILE') && this.featureToggleService.isVisible('COMMITTEE.DETAILS'),
        false,
        'pi pi-user',
        () => this.insertDetailsComponent(),
        [],
        'selectedMenu',
      ),
      FOLLOW_UP: new MenuItemConfig(
        'FollowupsList',
        this.translateData.FOLLOW_UP,
        true,
        this.featureToggleService.isVisible('COMMITTEE.FOLLOW_UP'),
        false,
        'fa fa-address-book-o',
        this.insertFollowUpComponent,
        [],
        'selectedMenu',
      ),
      SIGNATURE: new MenuItemConfig(
        'SignatureList',
        this.translateData.SIGNATURE,
        true,
        this.isComponentVisible('COMMITTEE_SIGNATURE') && this.featureToggleService.isVisible('COMMITTEE.SIGNATURE'),
        false,
        'fa fa-check-square-o',
        this.insertSignatureComponent,
        [],
        'selectedMenu',
      ),
      PRESENCE_FORM: new MenuItemConfig(
        'SignatureList',
        this.translateData.PRESENCE_FORM,
        true,
        this.isComponentVisible('COMMITTEE_PRESENCE_FORM') &&
          this.featureToggleService.isVisible('COMMITTEE.PRESENCE_FORM'),
        false,
        'pi pi-users',
        this.insertPresenceFormComponent,
        [],
        'selectedMenu',
      ),
    };
    Object.keys(COMMITTEE_SIDEBAR_SECTIONS).forEach((key) => {
      this.LoadViewByIndexMap.set(key, COMMITTEE_SIDEBAR_SECTIONS[key]);
    });
    this.items = [...this.LoadViewByIndexMap.values()];
  }

  getPrivilegeSets(): Observable<any> {
    let id = this.data.committeeId;
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('committee', id);
  }
  isComponentVisible(componentName: any): boolean {
    return this.accessRightsViewSet.includes(componentName);
  }

  isComponentReadOnly(componentName: any): boolean {
    return !this.accessRightsEditSet.includes(componentName);
  }
  displayPrimaryComponent() {
    if (this.isComponentVisible('COMMITTEE_PROFILE')) {
      this.insertDetailsComponent();
    } else {
      this.insertFollowUpComponent();
    }
  }

  setComponenentReadOnly(data, componentName) {
    if (!this.data?.readOnly) {
      data.audit = false;
      data.isReadOnlyAccessRights = this.isComponentReadOnly(componentName);
      data.field = 'committee';
    }
  }
}

import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { MenuItemConfig } from '../../../utils/models/menu-item-config';
import { ContactDashboardComponent } from '../contact-dashboard/contact-dashboard.component';
import { ContactMainInformationComponent } from '../contact-main-information/contact-main-information.component';
import { ContactOtherDetailsComponent } from '../contact-other-details/contact-other-details.component';
import { isNil } from 'lodash';
import { Contact, CustomSectionDetails, CustomTabView } from 'models-lib';
import { Observable } from 'rxjs';
import { CustomDynamicTabViewComponent } from 'form-builder-lib';
import { ContactService } from '../../services/contact.service';

@Component({
  selector: 'app-contact-overview',
  templateUrl: './contact-overview.component.html',
  styleUrls: ['./contact-overview.component.css'],
})
export class ContactOverviewComponent implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  @Input() data: any;
  @Input() accessRightsViewSet: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  customSection: CustomSectionDetails;
  itemsMenu: MenuItem[] = [];
  selectedElement: number = 0;
  contact: Contact = new Contact();

  constructor(
    private renderer: Renderer2,
    private componentFactoryResolver: ComponentFactoryResolver,
    private contactService: ContactService,
  ) {}

  ngOnInit(): void {
    this.initButtons();
    if (!isNil(this.data) && this.data.id != null) this.insertContactDashboardComponent();
    else {
      this.selectedElement = 1;
      this.insertContactMainInformationComponent();
    }
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
  getContactById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getContactById(id);
    }
    return this.contactService.getContactByIdAtSpecificRevision(id, revisionId);
  }
  async createCustomDynamicTabView(tabView: CustomTabView) {
    console.log(this.data);

    if (isNil(this.data) || this.data.id == null) return;
    this.container.clear();
    await this.getContactDetails();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const dynamicTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomDynamicTabViewComponent);
    const customDynamicTabViewComponent: ComponentRef<CustomDynamicTabViewComponent> = dynamicTabViewFactory.create(
      this.container.parentInjector,
    );
    customDynamicTabViewComponent.instance.data = {
      ...this.contact,
      readOnly: this.data.readOnly,
      audit: this.data.audit,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      field: this.data.field,
      relatedToEntity: this.data?.relatedToEntity,
    };
    customDynamicTabViewComponent.instance.customTabView = tabView;
    this.container.insert(customDynamicTabViewComponent.hostView);
  }

  async getContactDetails() {
    this.contact = await this.getContactById(this.data.id, this.data.revisionId).toPromise();
  }

  private initButtons() {
    this.itemsMenu = [
      new MenuItemConfig('overviewTab', '', false, true, this.data == null || this.data.id == null, 'pi pi-home', () =>
        this.insertContactDashboardComponent(),
      ),
      new MenuItemConfig('mainInformationTab', 'Main Information', false, true, false, '', () =>
        this.insertContactMainInformationComponent(),
      ),
      new MenuItemConfig(
        'contactDetailsTab',
        'Contact Details',
        false,
        true,
        this.data == null || this.data.id == null,
        '',
        () => this.insertContactOtherDetailsComponent(),
      ),
    ];
    this.addDynamicCustomTabViews();
  }

  private addDynamicCustomTabViews() {
    for (let tabView of this.customSection.customTabViews) {
      if (tabView.isDynamicTabView)
        this.itemsMenu.push(
          new MenuItemConfig('', tabView.tabViewName, false, true, this.data == null || this.data.id == null, '', () =>
            this.createCustomDynamicTabView(tabView),
          ),
        );
    }
  }

  private insertContactDashboardComponent() {
    if (isNil(this.data) || this.data.id == null) return;
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const dashboardFactory = this.componentFactoryResolver.resolveComponentFactory(ContactDashboardComponent);
    const overviewComponent: ComponentRef<ContactDashboardComponent> = dashboardFactory.create(
      this.container.parentInjector,
    );
    overviewComponent.instance.accessRightsViewSet = this.accessRightsViewSet;
    overviewComponent.instance.data = { ...this.data };
    this.container.insert(overviewComponent.hostView);
  }

  private insertContactMainInformationComponent() {
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const contactMainInformationFactory = this.componentFactoryResolver.resolveComponentFactory(
      ContactMainInformationComponent,
    );
    const contactMainInformationComponent: ComponentRef<ContactMainInformationComponent> =
      contactMainInformationFactory.create(this.container.parentInjector);
    contactMainInformationComponent.instance.data = { ...this.data };
    contactMainInformationComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'main information',
    );
    contactMainInformationComponent.instance.dataChangeEvent.subscribe((results) => {
      this.dataChangeEvent.emit(results);
    });
    contactMainInformationComponent.instance.closeEvent.subscribe((results) => {
      this.closeEvent.emit(results);
    });
    this.container.insert(contactMainInformationComponent.hostView);
  }

  private insertContactOtherDetailsComponent() {
    if (isNil(this.data) || this.data.id == null) return;
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const contactOtherDetailsFactory =
      this.componentFactoryResolver.resolveComponentFactory(ContactOtherDetailsComponent);
    const contactOtherDetailsComponent: ComponentRef<ContactOtherDetailsComponent> = contactOtherDetailsFactory.create(
      this.container.parentInjector,
    );
    contactOtherDetailsComponent.instance.data = { ...this.data };
    contactOtherDetailsComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Contact Details',
    );
    contactOtherDetailsComponent.instance.dataChangeEvent.subscribe((results) => {
      this.dataChangeEvent.emit(results);
      this.insertContactOtherDetailsComponent();
    });
    this.container.insert(contactOtherDetailsComponent.hostView);
  }
}

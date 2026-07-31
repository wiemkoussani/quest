import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  Input,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { CustomSectionDetails, CustomTabView, MenuItemConfig } from 'models-lib';
import { CustomDynamicTabViewComponent } from '../custom-dynamic-tab-view/custom-dynamic-tab-view.component';

@Component({
  selector: 'lib-custom-dynamic-section',
  templateUrl: './custom-dynamic-section.component.html',
  styleUrls: ['./custom-dynamic-section.component.css'],
})
export class CustomDynamicSectionComponent implements OnInit {
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  @Input() data: any;
  @Input() loadMethod: () => Promise<void>;
  itemsMenu: MenuItem[] = [];
  customSection: CustomSectionDetails;
  selectedElement: number = 0;
  entity: any;
  constructor(private renderer: Renderer2, private componentFactoryResolver: ComponentFactoryResolver) {}

  async ngOnInit(): Promise<void> {
    this.initButtons();
    if (
      this.customSection != null &&
      this.customSection.customTabViews != null &&
      this.customSection.customTabViews.length > 0
    )
      await this.createCustomDynamicTabView(this.customSection.customTabViews[0]);
  }

  private initButtons() {
    if (this.customSection != null) {
      for (let customTabView of this.customSection.customTabViews) {
        this.itemsMenu.push(
          new MenuItemConfig('', customTabView.tabViewName, false, true, false, '', () =>
            this.createCustomDynamicTabView(customTabView),
          ),
        );
      }
    }
  }

  async triggerLoadMethod() {
    if (this.loadMethod) {
      try {
        this.entity = await this.loadMethod();
      } catch (err) {
        console.error(err);
      }
    }
  }
  private async createCustomDynamicTabView(customTabView: CustomTabView) {
    this.container.clear();
    await this.triggerLoadMethod();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const dynamicTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomDynamicTabViewComponent);
    const customDynamicTabViewComponent: ComponentRef<CustomDynamicTabViewComponent> = dynamicTabViewFactory.create(
      this.container.parentInjector,
    );
    customDynamicTabViewComponent.instance.data = {
      ...this.entity,
      readOnly: this.data.readOnly,
      audit: this.data.audit,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      field: this.data.field,
      customSectionName: this.customSection.sectionName,
      relatedToEntity: this.data.relatedToEntity
    };
    customDynamicTabViewComponent.instance.customTabView = customTabView;
    this.container.insert(customDynamicTabViewComponent.hostView);
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
}

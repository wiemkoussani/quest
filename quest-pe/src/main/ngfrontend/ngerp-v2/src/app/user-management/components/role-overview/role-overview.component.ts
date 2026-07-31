import { AfterViewInit, Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { RoleType } from '../../models/role-type.enum';
import { RolesComponent } from '../roles/roles.component';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';

@Component({
  selector: 'app-role-overview',
  templateUrl: './role-overview.component.html',
  styleUrls: ['./role-overview.component.css'],
})
export class RoleOverviewComponent implements OnInit {
  @ViewChild('staticContainer', { read: ViewContainerRef })
  set staticRoleContainer(container: ViewContainerRef | undefined) {
    if (container) {
      this.injectRolesComponent(RoleType.STATIC, container);
    }
  }
  @ViewChild('dynamicContainer', { read: ViewContainerRef })
  set dynamicRoleContainer(container: ViewContainerRef | undefined) {
    if (container) {
      this.injectRolesComponent(RoleType.DYNAMIC, container);
    }
  }
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    public featureToggleService: FeatureToggleService,
  ) {}

  ngOnInit(): void {}

  injectRolesComponent(roleType: RoleType, container: ViewContainerRef) {
    container.detach();
    const roleComponentfactory = this.componentFactoryResolver.resolveComponentFactory(RolesComponent);
    const roleComponent = roleComponentfactory.create(container.parentInjector);
    roleComponent.instance.data = { roleType };
    container.insert(roleComponent.hostView);
  }
}

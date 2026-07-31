import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UserAddEditComponent } from '../user-add-edit/user-add-edit.component';
import { Window } from 'window-lib';
import { UserDynamicLinkComponent } from '../user-dynamic-link/user-dynamic-link.component';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.css'],
})
export class UserManagementComponent extends Window implements OnInit {
  @ViewChild('EditUser', { read: ViewContainerRef, static: true })
  editUserContainer: ViewContainerRef;
  @ViewChild('DynamicLink', { read: ViewContainerRef, static: true })
  dynamicLinkContainer: ViewContainerRef;
  viewDisplayByIndex: Map<number, any> = new Map();

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
  ) {
    super();
    this.viewDisplayByIndex.set(0, this.injectUserProfile);
    this.viewDisplayByIndex.set(1, this.injectUserDynamicLink);
  }

  ngOnInit() {
    this.injectUserProfile();
  }

  onTabChange(event) {
    this.viewDisplayByIndex.get(event.index)();
  }

  injectUserProfile = () => {
    this.editUserContainer.clear();
    const userAddEditConfigFactory = this.componentFactoryResolver.resolveComponentFactory(UserAddEditComponent);
    const userAddEditConfigComponent = userAddEditConfigFactory.create(this.editUserContainer.parentInjector);
    userAddEditConfigComponent.instance.data = this.data;
    this.editUserContainer.insert(userAddEditConfigComponent.hostView);
    userAddEditConfigComponent.instance.dataChangeEvent.subscribe(() => {
      this.dataChangeEvent.emit();
    });
  };

  injectUserDynamicLink = () => {
    this.dynamicLinkContainer.clear();
    const userDynamicLinkConfigFactory =
      this.componentFactoryResolver.resolveComponentFactory(UserDynamicLinkComponent);
    const userDynamicLinkConfigComponent = userDynamicLinkConfigFactory.create(
      this.dynamicLinkContainer.parentInjector,
    );
    userDynamicLinkConfigComponent.instance.data = this.data;
    this.dynamicLinkContainer.insert(userDynamicLinkConfigComponent.hostView);
  };
}

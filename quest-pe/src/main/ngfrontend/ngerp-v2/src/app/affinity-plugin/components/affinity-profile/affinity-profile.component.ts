import { Component, OnInit, ComponentFactoryResolver, ViewContainerRef, ViewChild } from '@angular/core';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { TrackedListsComponent } from '../tracked-lists/tracked-lists.component';
import { AffinityTaskComponent } from '../affinity-task/affinity-task.component';
import { AffinityUserListComponent } from '../affinity-user-list/affinity-user-list.component';

@Component({
  selector: 'app-affinity-profile',
  templateUrl: './affinity-profile.component.html',
  styleUrls: ['./affinity-profile.component.css'],
})
export class AffinityProfileComponent implements OnInit {
  @ViewChild('TrackedList', { read: ViewContainerRef, static: true }) trackedListContainer: ViewContainerRef;
  @ViewChild('AffinityTask', { read: ViewContainerRef, static: true }) affinityTaskContainer: ViewContainerRef;
  @ViewChild('AffinityUser', { read: ViewContainerRef, static: true }) affinityUserContainer: ViewContainerRef;

  viewDisplayByIndex: Map<number, any> = new Map();

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
  ) {
    this.viewDisplayByIndex.set(0, this.injectTrackedListComponent);
    this.viewDisplayByIndex.set(1, this.injectAffinityTasksComponent);
    this.viewDisplayByIndex.set(2, this.injectAffinityUserComponent);
  }

  ngOnInit() {
    this.injectTrackedListComponent();
  }
  onTabChange(event) {
    this.viewDisplayByIndex.get(event.index)();
  }
  injectTrackedListComponent = () => {
    this.trackedListContainer.detach();
    const trackedListFactory = this.componentFactoryResolver.resolveComponentFactory(TrackedListsComponent);
    const trackedListsComponent = trackedListFactory.create(this.trackedListContainer.parentInjector);
    this.trackedListContainer.insert(trackedListsComponent.hostView);
  };

  injectAffinityTasksComponent = () => {
    this.affinityTaskContainer.detach();
    const affinityTaskFactory = this.componentFactoryResolver.resolveComponentFactory(AffinityTaskComponent);
    const affinityTaskComponent = affinityTaskFactory.create(this.affinityTaskContainer.parentInjector);
    this.affinityTaskContainer.insert(affinityTaskComponent.hostView);
  };
  injectAffinityUserComponent = () => {
    this.affinityUserContainer.detach();
    const affinityUserFactory = this.componentFactoryResolver.resolveComponentFactory(AffinityUserListComponent);
    const affinityUserComponent = affinityUserFactory.create(this.affinityUserContainer.parentInjector);
    this.affinityUserContainer.insert(affinityUserComponent.hostView);
  };
}

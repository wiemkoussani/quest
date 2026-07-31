import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { GrantProjectDetailsComponent } from './grant-project-details/grant-project-details.component';
import { ProjectDetailsTabs } from '../../models/ProjectDetailsTabs';
import { GrantListComponent } from '../grant-list/grant-list.component';
import { GrantManagementService } from '../../services/grant-management.service';
import { Project } from '../../models/Project';
import { FtiGrant } from '../../models/FtiGrant';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-grant-project-list-window',
  templateUrl: './grant-project-window.component.html',
  styleUrls: ['./grant-project-window.component.css'],
})
export class GrantProjectWindowComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  tabConfigMap: Map<number, any> = new Map<number, any>();
  project: Project;
  projectGrants: FtiGrant[] = [];
  translationData: any;
  items: MenuItem[] = [];

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private grantManagementService: GrantManagementService,
    private translate: TranslateService,
  ) {
    this.getTranslatedLabels();
  }

  ngOnInit(): void {
    this.setMenuBarItems();
    this.setProject();
    this.createProjectDetailsComponent();
    this.populateTabConfigMap();
    this.getGrantsByProject();
  }

  setProject() {
    this.project = this.data;
  }
  setMenuBarItems() {
    this.items = [
      {
        label: this.translationData.PROFILE,
        icon: 'profile-icon',
        command: (event) => {
          this.onTabChange(ProjectDetailsTabs.PROFILE);
        },
      },
      {
        label: this.translationData.GRANT,
        icon: 'profile-icon',
        command: (event) => {
          this.onTabChange(ProjectDetailsTabs.GRANT);
        },
      },
    ];
  }

  getTranslatedLabels() {
    this.translate.get('GRANT').subscribe((res) => {
      this.translationData = res;
    });
  }
  populateTabConfigMap() {
    this.tabConfigMap.set(ProjectDetailsTabs.PROFILE, {
      injectionHandler: this.createProjectDetailsComponent,
    });
    this.tabConfigMap.set(ProjectDetailsTabs.GRANT, {
      injectionHandler: this.createGrantDetailsComponent,
    });
  }
  onTabChange(tab: number) {
    this.setSelectedStyleClass(tab);
    this.container.clear();
    this.tabConfigMap.get(tab).injectionHandler();
  }

  setSelectedStyleClass(rank: number) {
    this.items.map((item) => {
      if (this.items.indexOf(item) == rank) {
        item.styleClass = 'selectedMenu';
      } else {
        item.styleClass = '';
      }
    });
  }

  createProjectDetailsComponent = () => {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(GrantProjectDetailsComponent);
    const projectDetailsComponentRef = this.container.createComponent(profileFactory);
    projectDetailsComponentRef.instance.data = { ...this.data };
    projectDetailsComponentRef.instance.dataChangeEvent.subscribe((results) => {
      this.dataChangeEvent.emit(results);
    });
    projectDetailsComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };

  createGrantDetailsComponent = () => {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(GrantListComponent);
    const grantListComponentComponentRef = this.container.createComponent(profileFactory);
    grantListComponentComponentRef.instance.data = { projectId: this.data.id };
    grantListComponentComponentRef.instance.dataChangeEvent.subscribe((results) => {
      this.dataChangeEvent.emit(results);
    });
    grantListComponentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };

  closeWindow() {
    this.closeEvent.emit();
  }

  getGrantsByProject() {
    this.grantManagementService.getGrantsByProject(this.project.id).subscribe((res) => {
      this.projectGrants = res;
    });
  }
}

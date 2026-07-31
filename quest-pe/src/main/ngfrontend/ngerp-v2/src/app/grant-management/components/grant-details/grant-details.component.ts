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
import { FtiGrantDetailsTabs } from '../../models/FtiGrantsEnum';
import { TranslateService } from '@ngx-translate/core';
import { MenuItem } from 'primeng/api';
import { handleSidebarItemsFocus } from 'utils-lib';
import { GrantProfileComponent } from '../grant-profile/grant-profile.component';
import { GrantDocumentsComponent } from '../grant-documents/grant-documents.component';
import { GrantTeamComponent } from '../grant-team/grant-team.component';
import { GrantProcessComponent } from '../grant-process/grant-process.component';

@Component({
  selector: 'app-grant-details',
  templateUrl: './grant-details.component.html',
  styleUrls: ['./grant-details.component.css'],
})
export class GrantDetailsComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();

  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  translationData: any;
  items: MenuItem[] = [];
  tabConfigMap: Map<number, any> = new Map<number, any>();
  constructor(private componentFactoryResolver: ComponentFactoryResolver, private translate: TranslateService) {
    this.getTranslatedLabels();
  }

  async ngOnInit() {
    this.initializeSideBarTabItems();
    this.populateTabConfigMap();
    this.createProfileComponent();
    handleSidebarItemsFocus();
  }

  initializeSideBarTabItems() {
    this.items = [
      {
        label: this.translationData.PROFILE,
        icon: 'fa fa-info-circle',
        command: () => {
          this.onTabChange(FtiGrantDetailsTabs.PROFILE);
        },
      },
    ];
    this.items.push({
      label: this.translationData.DOCUMENTS,
      icon: 'fa fa-folder-open',
      disabled: this.data == null,
      command: () => {
        this.onTabChange(FtiGrantDetailsTabs.DOCUMENTS);
      },
    });
    this.items.push({
      label: this.translationData.STATUS,
      icon: 'fa fa-circle-o-notch',
      command: () => {
        this.onTabChange(FtiGrantDetailsTabs.STATUS);
      },
    });
    this.items.push({
      label: this.translationData.TEAM,
      icon: 'fa fa-users',
      command: () => {
        this.onTabChange(FtiGrantDetailsTabs.TEAM);
      },
    });
    this.items[0].styleClass = 'selectedMenu';
  }

  populateTabConfigMap() {
    this.tabConfigMap.set(FtiGrantDetailsTabs.PROFILE, {
      injectionHandler: this.createProfileComponent,
    });
    this.tabConfigMap.set(FtiGrantDetailsTabs.STATUS, {
      injectionHandler: this.createStatusComponent,
    });
    this.tabConfigMap.set(FtiGrantDetailsTabs.TEAM, {
      injectionHandler: this.createTeamComponent,
    });
    this.tabConfigMap.set(FtiGrantDetailsTabs.DOCUMENTS, {
      injectionHandler: this.createDocumentsComponent,
    });
  }
  createProfileComponent = () => {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(GrantProfileComponent);
    const profileComponentRef = this.container.createComponent(profileFactory);
    profileComponentRef.instance.data = { ...this.data };
    profileComponentRef.instance.dataChangeEvent.subscribe(() => {});
    profileComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createStatusComponent = () => {
    const statusFactory = this.componentFactoryResolver.resolveComponentFactory(GrantProcessComponent);
    const statusComponentRef = this.container.createComponent(statusFactory);
    statusComponentRef.instance.data = this.data;
    statusComponentRef.instance.dataChangeEvent.subscribe(() => {});
    statusComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
  createTeamComponent = () => {
    const teamFactory = this.componentFactoryResolver.resolveComponentFactory(GrantTeamComponent);
    const teamComponent = teamFactory.create(this.container.parentInjector);
    teamComponent.instance.grant = this.data;
    this.container.insert(teamComponent.hostView);
  };
  createDocumentsComponent = () => {
    const DocumentFactory = this.componentFactoryResolver.resolveComponentFactory(GrantDocumentsComponent);
    const documentComponentRef = this.container.createComponent(DocumentFactory);
    documentComponentRef.instance.data = { ...this.data };
    documentComponentRef.instance.africinvestEntity = this.data;
    documentComponentRef.instance.closeEvent.subscribe(() => this.closeWindow());
  };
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
  closeWindow() {
    this.closeEvent.emit('close');
  }

  getTranslatedLabels() {
    this.translate.get('GRANT').subscribe((res) => {
      this.translationData = res;
    });
  }
}

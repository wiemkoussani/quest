import { Component, EventEmitter, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { GrantProjectListComponent } from 'src/app/grant-management/components/grant-project-list/grant-project-list.component';
import { GrantListComponent } from 'src/app/grant-management/components/grant-list/grant-list.component';
import { GrantCompanyListComponent } from 'src/app/grant-management/components/grant-company-list/grant-company-list.component';

@Component({
  selector: 'app-contact-grants-details',
  templateUrl: './contact-grants-details.component.html',
  styleUrls: ['./contact-grants-details.component.css'],
})
export class ContactGrantsDetailsComponent implements OnInit {
  data: any;
  @Output() closeEvent = new EventEmitter();
  @ViewChild('companies', { read: ViewContainerRef, static: true })
  companiesListContainerRef: ViewContainerRef;
  @ViewChild('projects', { read: ViewContainerRef, static: true })
  projectsListComponentRef: ViewContainerRef;
  @ViewChild('grants', { read: ViewContainerRef, static: true })
  grantsListComponentRef: ViewContainerRef;
  constructor(private moduleLoadService: ModuleLoadService) {}

  ngOnInit(): void {
    this.createGrantCompaniesComponent();
  }
  onTabChange(event) {
    switch (event.index) {
      case 0: {
        console.log('AboutTheCompany');
        this.companiesListContainerRef.detach();
        this.moduleLoadService.loadModule(GrantCompanyListComponent).then(() => {
          const companiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantCompanyListComponent);
          const companyComponent = companiesFactory.create(this.companiesListContainerRef.parentInjector);
          let data: any = { ...this.data };
          companyComponent.instance.data = data;
          this.companiesListContainerRef.insert(companyComponent.hostView);
        });
        break;
      }
      case 1: {
        console.log('Activities&Meetings');
        this.projectsListComponentRef.detach();
        this.moduleLoadService.loadModule(GrantProjectListComponent).then(() => {
          const projectsFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantProjectListComponent);
          const projectsComponent = projectsFactory.create(this.projectsListComponentRef.parentInjector);
          let data: any = { ...this.data };
          projectsComponent.instance.data = data;
          this.projectsListComponentRef.insert(projectsComponent.hostView);
        });

        break;
      }
      case 2: {
        console.log('contacts');
        this.grantsListComponentRef.detach();
        this.moduleLoadService.loadModule(GrantListComponent).then(() => {
          const grantsFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantListComponent);
          const grantsComponent = grantsFactory.create(this.grantsListComponentRef.parentInjector);
          grantsComponent.instance.data = { ...this.data };
          this.grantsListComponentRef.insert(grantsComponent.hostView);
        });
        break;
      }
    }
  }
  createGrantCompaniesComponent() {
    this.moduleLoadService.loadModule(GrantCompanyListComponent).then(() => {
      const companiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(GrantCompanyListComponent);
      const companiesComponent = companiesFactory.create(this.companiesListContainerRef.parentInjector);
      let data: any = { ...this.data };
      companiesComponent.instance.data = data;
      companiesComponent.instance.closeEvent.subscribe((val) => this.closeEvent.emit());
      this.companiesListContainerRef.insert(companiesComponent.hostView);
    });
  }
}

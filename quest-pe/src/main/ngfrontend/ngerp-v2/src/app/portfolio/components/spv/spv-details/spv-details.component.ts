import {
  Component,
  OnInit,
  ComponentFactoryResolver,
  ViewChild,
  ViewContainerRef,
  Output,
  EventEmitter,
  Type,
} from '@angular/core';
import { SpvService } from 'src/app/portfolio/services/spv.service';
import { ProfileComponent } from './profile/profile.component';
import { FinancialsComponent } from './financials/financials.component';
import { ShareholdersListComponent } from 'src/app/shareholding/components/shareholders-list/shareholders-list.component';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { NewShareholdersComponent } from '../../../../shareholding/components/new-shareholders/new-shareholders.component';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { CustomModuleFormDetails, CustomSectionDetails } from 'models-lib';
import { FormBuilderService } from '../../../../custom-form/services/form-builder.service';

@Component({
  selector: 'app-spv-details',
  templateUrl: './spv-details.component.html',
  styleUrls: ['./spv-details.component.css'],
})
export class SpvDetailsComponent implements OnInit {
  @ViewChild('profileComponent', { read: ViewContainerRef, static: true }) profileContainer: ViewContainerRef;
  @ViewChild('shareholderComponent', { read: ViewContainerRef, static: true }) shareholderContainer: ViewContainerRef;
  @ViewChild('financialsComponent', { read: ViewContainerRef, static: true }) financialsContainer: ViewContainerRef;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: any;
  shareholderCustomFormModuleDetails: CustomModuleFormDetails;
  customSection: CustomSectionDetails;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private spvService: SpvService,
    private moduleLoaderService: ModuleLoadService,
    private featureToggleService: FeatureToggleService,
    private formBuilderService: FormBuilderService,
  ) {}

  async ngOnInit() {
    this.shareholderCustomFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('SHAREHOLDER')
      .toPromise();
    this.customSection = this.shareholderCustomFormModuleDetails.customSections.find(
      (section) =>
        section.sectionName === 'DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE' && section.isDynamicSection == false,
    );
    this.insertProfileComponent();
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.profileContainer.detach();
        this.insertProfileComponent();
        break;
      }
      case 1: {
        this.shareholderContainer.detach();
        let capTablesMode = this.featureToggleService.isApplicable('SHAREHOLDERS_MODE.CAP_TABLES');
        let shareholdingMode = this.featureToggleService.isApplicable('SHAREHOLDERS_MODE.SHAREHOLDING');
        let shareholdingComponent: Type<any>;
        if (capTablesMode) {
          shareholdingComponent = NewShareholdersComponent;
        } else if (shareholdingMode) {
          shareholdingComponent = ShareholdersListComponent;
        }
        this.moduleLoaderService.loadModule(shareholdingComponent).then(() => {
          const shareholderFactory = this.moduleLoaderService.cfr.resolveComponentFactory(shareholdingComponent);
          const shareholderComponent = shareholderFactory.create(this.shareholderContainer.parentInjector);
          shareholderComponent.instance.readOnly = !isNil(this.data.readOnly);
          shareholderComponent.instance.revisionId = !isNil(this.data.readOnly) && this.data.revisionId;

          console.log(this.data);
          shareholderComponent.instance.data = {
            spv: this.data,
            entity: this.data,
            entityType: 'SPV',
            customTabView: this.customSection.customTabViews.find(
              (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Shareholding',
            ),
            customSection: this.customSection,
          };
          /* shareholderComponent.instance.spv = this.data;
          shareholderComponent.instance.isBySpv = true; */
          this.shareholderContainer.insert(shareholderComponent.hostView);
        });
        break;
      }
      case 2: {
        this.financialsContainer.detach();
        const financialsFactory = this.componentFactoryResolver.resolveComponentFactory(FinancialsComponent);
        const financialsComponent = financialsFactory.create(this.financialsContainer.parentInjector);
        financialsComponent.instance.data = this.data;
        this.financialsContainer.insert(financialsComponent.hostView);
        break;
      }
    }
  }

  insertProfileComponent() {
    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(ProfileComponent);
    const profileComponent = profileFactory.create(this.profileContainer.parentInjector);
    profileComponent.instance.data = this.data;
    profileComponent.instance.closeEvent.subscribe((res) => this.onCloseEvent());
    this.profileContainer.insert(profileComponent.hostView);
  }

  onCloseEvent() {
    this.closeEvent.emit();
    this.dataChangeEvent.emit();
  }
}

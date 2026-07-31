import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { DeleteConfigurationReferredUsers } from '../../models/delete-configuration-referred-users';
import { DELETE_CONFIGURATION_RELATED_ENTITES } from '../../parameter-config';
import { ParametersService } from '../../services/parameters.service';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { BehavioralConfiguration } from '../../models/behavioral-configuration';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { INTRO_CONFIG_ADMINISTRATION, WindowConfigService, WindowService } from 'window-lib';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-delete-configuration',
  templateUrl: './delete-configuration.component.html',
  styleUrls: ['./delete-configuration.component.css'],
})
export class DeleteConfigurationComponent extends AuditComponent implements OnInit {
  configs: DeleteConfigurationReferredUsers[] = [];
  relatedEntites: string[] = DELETE_CONFIGURATION_RELATED_ENTITES;
  FUND: string;
  DEAL: string;
  DEAL_DOCUMENT: string;
  radioName = '';
  translateData: any;
  constructor(
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private parameteresService: ParametersService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);

    this.relatedEntites.map((type) => {
      var config: DeleteConfigurationReferredUsers = new DeleteConfigurationReferredUsers();
      config.relatedEntityType = type;
      config.deleteValidationRequired = false;
      config.taskOpportunityValidationRequired = false;
      config.accessRightValidationRequired = false;
      config.includeSuperAdminForDeleteValidation = false;
      config.includeSuperAdminForRbacValidation = false;
      this.configs.push(config);
    });
  }

  ngOnInit() {
    if (!isNil(this.data) && this.data.readOnly) {
      this.relatedEntites = [];
      this.relatedEntites.push(this.data.config.relatedEntityType);
      this.radioName = 'audit';
    }

    this.parameteresService.getDeleteConfigurations().subscribe((res) => {
      res.map((config) => {
        this.configs
          .filter((conf) => conf.relatedEntityType == config.relatedEntityType)
          .map((elt) => {
            elt.id = config.id;
            elt.deletionReferredUsers = config.deletionReferredUsers.map((user) => this.convertToName(user));
            elt.topManagementUsers = config.topManagementUsers.map((user) => this.convertToName(user));
            elt.primaryAssessmentUsers = config.primaryAssessmentUsers.map((user) => this.convertToName(user));
            elt.relatedEntityType = config.relatedEntityType;
            elt.deleteValidationRequired = config.deleteValidationRequired;
            elt.taskOpportunityValidationRequired = config.taskOpportunityValidationRequired;
            elt.accessRightValidationRequired = config.accessRightValidationRequired;
            elt.includeSuperAdminForDeleteValidation = config.includeSuperAdminForDeleteValidation;
            elt.includeSuperAdminForRbacValidation = config.includeSuperAdminForRbacValidation;
            elt.accessRightReferredUsers = config.accessRightReferredUsers.map((user) => this.convertToName(user));
          });
      });
    });
  }
  viewHistory(entity?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.history;
    let title = 'Revisions';
    var data = { entity: this.getConfigModelByType(entity), entityName: EntityAuditEnum.ENTITY_CONFIGURATION };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  cancel() {
    this.closeEvent.emit();
  }

  getConfigModelByType(relatedEntity: string): DeleteConfigurationReferredUsers {
    if (!isNil(this.data) && this.data.readOnly) return this.data.config;
    return this.configs.filter((conf) => conf.relatedEntityType == relatedEntity)[0];
  }

  save() {
    if (!this.validSave()) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Referred users can not be empty ',
        'Error',
      );
      return;
    }
    this.parameteresService.saveDeleteConfigurations(this.configs).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Behavioral configuration saved successfully',
        'Success',
      );
      this.closeEvent.emit();
    });
  }

  handleUnrequiredValidation(entity: string, relatedTo: string) {
    this.getConfigModelByType(entity)[relatedTo == 'deletion' ? 'deletionReferredUsers' : 'accessRightReferredUsers'] =
      [];
    this.getConfigModelByType(entity)[
      relatedTo == 'deletion' ? 'includeSuperAdminForDeleteValidation' : 'includeSuperAdminForRbacValidation'
    ] = false;
  }

  validSave(): boolean {
    return this.configs.every((config) => this.checkValidInputsByEntity(config.relatedEntityType));
  }

  checkValidInputsByEntity(entity: string): boolean {
    return (
      (this.getConfigModelByType(entity).deleteValidationRequired
        ? this.getConfigModelByType(entity).deletionReferredUsers.length != 0
        : true) &&
      (this.getConfigModelByType(entity).accessRightValidationRequired
        ? this.getConfigModelByType(entity).accessRightReferredUsers.length != 0
        : true)
    );
  }
}

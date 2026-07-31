import { Component, OnInit } from '@angular/core';
import { TableConfig } from '../../config/audits.config';
import { Revision } from '../../models/revision';
import { AuditsService } from '../../services/audits.service';
import { Window, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { Subject } from 'rxjs';
import { TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { SharedAuditService } from '../../services/shared-audit.service';
import { EntityAuditEnum } from 'models-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { AccessRightsComponent } from 'src/app/access-rights/components/access-rights/access-rights.component';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';

@Component({
  selector: 'app-revisions-list',
  templateUrl: './revisions-list.component.html',
  styleUrls: ['./revisions-list.component.css'],
})
export class RevisionsListComponent extends Window implements OnInit {
  tableDirective: TableDirective;
  revisions: Revision[] = [];
  totalRecords: number = 0;
  destroyed$: Subject<{}> = new Subject();
  display: boolean = false;
  newValue: any;
  service: any;
  tableUtil: TableUtil = new TableUtil();

  constructor(
    private auditService: AuditsService,
    private sharedService: SharedAuditService,
    private windowService: WindowService,
    private accessRightsService: AccessRightsService,
  ) {
    super();
  }

  ngOnInit(): void {
    if (this.data.entityName == EntityAuditEnum.TEAM_DEFINITION) {
      if (this.data.relatedTo) {
        this.service = this.auditService.loadTeamDefinitionAuditPage;
      } else {
        this.service = this.auditService.loadWorkflowTeamDefinitionAuditPage;
      }
    } else {
      this.auditService.setEntityName(this.data.entityName);
      if (!isNil(this.data.entity) && !isNil(this.data.entity.id)) {
        this.auditService.setEntityId(this.data.entity.id);
        this.service = this.auditService.loadAuditPage;
      } else this.service = this.auditService.getDeletedEntities;
    }
    this.tableUtil = new TableUtil(
      this.service,
      TableConfig.getAuditsTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }

  displayDialogButton(revision?) {
    if (
      this.data.entityName == 'Parameter' ||
      this.data.entityName == 'CurrencyParameter' ||
      this.data.entityName == 'DocumentCategory' ||
      this.data.entityName == 'Region' ||
      this.data.entityName == 'SubRegion' ||
      this.data.entityName == 'Country' ||
      this.data.entityName == 'Office' ||
      this.data.entityName == 'Sector' ||
      this.data.entityName == 'GroupIndustry' ||
      this.data.entityName == 'Industry' ||
      this.data.entityName == 'SubIndustry'
    ) {
      this.data.entityName == 'Office' ? revision.entity.officeName : revision.entity.name;
      return true;
    }
    return false;
  }

  showPanel(event, revision: any, overlaypanel: OverlayPanel) {
    this.newValue = revision.entity.name;
    overlaypanel.toggle(event);
  }

  async viewEntityState(revision) {
    let data: any = {
      readOnly: true,
      customTabView: this.data?.customTabView,
      customSection: this.data?.customSection,
    };
    if (this.data.customWorkflowId) {
      data['customWorkflowId'] = this.data.customWorkflowId;
    }
    data['id'] = revision.entity.id;
    data['revisionId'] = revision.revisionEntity.id;
    data['entityName'] = this.data.entityName;
    data['revisionDate'] = revision.revisionEntity.revisionDate;

    let utils: any = this.auditService.componentByEntityMap.get(this.data.entityName);
    data[utils.field] = { ...revision.entity };
    data['entity'] = { ...revision.entity };

    data['field'] = utils.field;
    if (revision.revisionType == 'DELETE') {
      data['isDeleted'] = true;
      if (this.data.entityName == 'Deal') {
        await this.auditService
          .getDeletedEntity(this.data.entityName, revision.entity.id)
          .toPromise()
          .then((res) => {
            revision.entity = { ...res.entity };
            data[utils.field] = { ...res.entity };
          });
      }
    }
    if (!isNil(utils.converter)) {
      utils.converter(data[utils.field]);
    }
    if (this.sharedService.isParent(utils.field) == true) {
      this.sharedService.setParententityState(
        {
          entity: revision.entity,
          fns: utils.calledFnNames,
        },
        utils.field,
      );
    } else
      this.sharedService.addChildEntityState(utils.field, {
        entity: revision.entity,
        fns: utils.calledFnNames,
      });

    if (data['field'] == 'dealShortcut') {
      data['company'] = this.data.company;
      data['config'] = this.data.config;
      data['deal'] = this.data.deal;
    }

    if (data['field'] == 'dealOverview') {
      data['operation'] = this.data.operation;
      data['operationOrigin'] = this.data.operationOrigin;
      if (data.isDeleted) {
        data['operation'] = 'profile';
        data['operationOrigin'] = 'pipeline';
      }
      data['isDealRBAC'] = true;
    }

    if (data['field'] == 'operationAccess') {
      data['operation'] = this.data.operation;
      data['roles'] = this.data.roles;
      data['displayMode'] = this.data.displayMode;
    }

    if (data['field'] == 'teamDefinition') {
      data.teamDefinition.teamGroupList = this.data.teamGroupList;
      data['deal'] = this.data.deal;
      data['teamGroupList'] = this.data.teamGroupList;
      data['fund'] = this.data.fund;
    }
    if (data['field'] == 'dynamicConfiguration' || data['field'] == 'fundDocumentAccessConfig') {
      data = { ...data, isFundRBAC: this.data.isFundRBAC, isDealRBAC: this.data.isDealRBAC };
      data['fundId'] = this.data.fundId;
      data['deal'] = this.data.deal;
      data['investor'] = this.data.investor;
      data['company'] = this.data.company;
    }
    if (data['field'] == 'processInstance') {
      data = { ...data, ...this.data };
      data['process'] = data.processInstance.processInstanceSummaryDto;
    }
    if (data['field'] == 'CompanyStatusDefinition') {
      data['statusesOptions'] = this.data.statusesOptions;
    }
    if (data['field'] == 'validators') {
      data['lastTeamGroupList'] = this.data.lastTeamGroupList;
    }
    if (data['field'] == 'overview') {
      data['isOverview'] = this.data.isOverview;
      data['overview'] = this.data.overview;
    }
    if (data['field'] == 'cashflow') {
      data['isOverview'] = this.data.isOverview;
      data['overview'] = this.data.overview;
    }

    if (data['field'] == 'signature' || data['field'] == 'ExitOutlook') {
      data = { ...data, ...this.data };
      //data['process']= data.processInstance.processInstanceSummaryDto;
    }
    if (data['field'] == 'exitOutlook') {
      data['deal'] = this.data.deal;
    }

    if (data['field'] == 'committeeMember') {
      data = { ...data, ...this.data };
    }
    if (data['field'] == 'ficheESG') {
      data = { ...data, ...this.data };
    }
    if (data['entityName'] == 'PayableType' || data['entityName'] == 'ReceivableType') {
      data['correspondantCashflowType'] = this.data.correspondantCashflowType;
    }
    if (data['field'] == 'committee' || data['field'] == 'presForm') {
      data['committeeId'] = this.data.committeeId;
    }
    if (
      data['entityName'] == 'Address' ||
      data['entityName'] == 'Email' ||
      data['entityName'] == 'Phone' ||
      data['entityName'] == 'Vehicle'
    ) {
      data = { ...data, ...this.data };
    }
    if (data['field'] == 'bidirectionalRelation' || data['field'] == 'userDynamicLink') {
      data['relationId'] = this.data.entity.linkId;
    }
    if (data['entityName'] == 'Instrument') {
      data['instrumentId'] = this.data.entity.id;
      data['type'] = this.data.entity.instrumentType;
    }
    if (data['entityName'] == 'Module') {
      this.accessRightsService.filterViewEditSetVisibilityModule(data['module']);
    }
    this.windowService.openWindowDeprecated(utils.component, data, utils.config);
  }
}

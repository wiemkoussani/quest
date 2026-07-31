import { Component, Input, OnInit } from '@angular/core';
import { CommitteeMember } from 'src/app/pipeline/models/committee-member';
import { GovernanceService } from '../../services/governance.service';
import { TableColumnEditorBackendService } from 'src/app/table/services/table-column-editor-backend.service';
import { isNil } from 'lodash';
import { TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { ComponentIdentifierForVisibilityEnum, TableColumn } from 'models-lib';
import { CommitteeMembership } from '../../models/committee-membership';

@Component({
  selector: 'app-commitee-member-list',
  templateUrl: './commitee-member-list.component.html',
  styleUrls: ['./commitee-member-list.component.css'],
})
export class CommiteeMemberListComponent implements OnInit {
  @Input() data;

  committeeMemberShips: CommitteeMembership[] = [];
  tableUtil;
  tableDirective: TableDirective;

  constructor(
    private governanceService: GovernanceService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private toggle: FeatureToggleService,
  ) {}

  ngOnInit(): void {
    this.data?.ruleRelated
      ? this.governanceService.ruleId.next(this.data.ruleId)
      : this.governanceService.ruleId.next(null);
    this.tableUtil = new TableUtil(
      this.governanceService.getCompanyGovernanceCommitteesRuleRelated,
      this.getCommiteeMembersTableColumns,
      null,
      this.getFieldMapping(),
    );
  }

  public getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    // fieldMapping.set('imageDto','image');
    return fieldMapping;
  }

  getCommiteeMembersTableColumns = () => {
    let tableColumns = this.getTableColumns();
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMMITTEE,
      tableColumns,
    );
  };

  public getTableColumns(): TableColumn[] {
    return [
      new TableColumn('Name', 'name', 'name', null, null, '', '', true, true, false, false, '', true),
      new TableColumn('End Date', 'endDate', 'endDate', null, null, '', '', false, false, false, false, '', true),
      new TableColumn(
        'Representing',
        'representing',
        'representing',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        true,
      ),
      new TableColumn('Start Date', 'from', 'from', null, null, '', '', true, true, false, false, '', true),
    ];
  }

  //   setGovernanceColumns() {
  //     this.tableColumns=TableColumnCommitteeService.getCommitteeTableColumns();
  //     this.tableColumnEditorBackendService.getTableColumnsDynamically(ComponentIdentifierForVisibilityEnum.COMMITTEE_STABLE,this.tableColumns);
  //   }
}

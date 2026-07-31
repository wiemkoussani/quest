import { Component, Input, OnInit } from '@angular/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ComponentIdentifierForVisibilityEnum, STableConfig, TableColumn } from 'models-lib';
import { TableAssociatedDealService } from '../../services/table-column-associated-deal.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-associated-deals',
  templateUrl: './associated-deals.component.html',
  styleUrls: ['./associated-deals.component.css'],
})
export class AssociatedDealsComponent implements OnInit {
  @Input() data!: any;
  tableColumns = TableAssociatedDealService.getAssociatedDealColumns(this.featureToggleService);

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: true,
  };

  constructor(
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
  ) {}

  ngOnInit(): void {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.ASSOCIATED_DEALS_STABLE,
      this.tableColumns,
    );
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.ASSOCIATED_DEALS_STABLE)
      .subscribe();
  }
}

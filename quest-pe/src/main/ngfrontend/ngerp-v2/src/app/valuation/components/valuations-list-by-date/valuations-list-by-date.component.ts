import { Component, OnInit, Input, ViewChild } from '@angular/core';
import { ValuationDTO } from '../../models/valuation-dto';
import { ValuationService } from '../../services/valuation.service';
import { isNil } from 'lodash';
import { Table } from 'primeng/table';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Fields as fields } from 'src/app/workflow/assets/fields';
import { PageQuery, TableColumn } from 'models-lib';
import { QTableValuationService } from '../../services/QTableValuationService';
import { TableConfig } from '../../valuation-config';
import { map, switchMap, toArray } from 'rxjs/operators';
import { from } from 'rxjs';

@Component({
  selector: 'app-valuations-list-by-date',
  templateUrl: './valuations-list-by-date.component.html',
  styleUrls: ['./valuations-list-by-date.component.css'],
})
export class ValuationsListByDateComponent implements OnInit {
  @Input() fund: any;
  valuations: ValuationDTO[] = [];
  isGlobal: boolean;
  fundId: number;
  tableColumns_: TableColumn[];

  @Input() set tableColumns(tableColumns: TableColumn[]) {
    this.tableColumns_ = tableColumns.filter((tableColumn) => !tableColumn.invisible);
  }

  constructor(
    private qTableValuationService: QTableValuationService,
    private featureToggleService: FeatureToggleService,
  ) {}

  ngOnInit() {
    this.loadValuations();
  }
  loadValuations() {
    this.getValuationListDto$().subscribe((res) => (this.valuations = [...res]));
  }
  getValuationListDto$() {
    return this.qTableValuationService.getValuationsPage(new PageQuery(1, 10, 0)).pipe(
      map((res) => new PageQuery(1, res['count'], 0)),
      switchMap((page) => this.qTableValuationService.getValuationsPage(page)),
      switchMap((res) => from(res['results'])),
      map((elem) => {
        let entry: ValuationDTO = new ValuationDTO();
        entry.convertToDto(elem);
        return entry;
      }),
      toArray(),
    );
  }
}

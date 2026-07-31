import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { InstrumentInfo } from '../models/instrumentInfo';
import { Observable, noop, BehaviorSubject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { TableConfig } from '../instrument-config';
import { TableColumnEditorBackendService } from 'src/app/table/services/table-column-editor-backend.service';
import { ActionInstrument } from '../models/action-instrument';
import { BondInstrument } from '../models/bond-instrument';
import { LoanInstrument } from '../models/loan-instrument';
import { ObligationInstrument } from '../models/obligation-instrument';
import { InvestVehicleActionInstrument } from '../models/invest-vehicule-action-instrument';
import { GrantInstrument } from '../models/grant-instrument';
import { OffBalanceSheetInstrument } from '../models/off-balance-sheet-instrument';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class InstrumentsService extends BaseHttpService {
  companyId;
  filter: BehaviorSubject<any> = new BehaviorSubject({});
  constructor(
    private httpClient: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  public saveInstrument(instrument: InstrumentInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/instrument-info`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, instrument, options);
  }

  public getInstrumentPage = (pageRequest: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/instrument-info/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageRequest.pageSize;
    if (pageRequest.pageNumber != null) {
      params.page = pageRequest.pageNumber;
    }
    if (pageRequest.searchTerm != null) {
      params.searchTerm = pageRequest.searchTerm;
    }
    if (this.companyId != null) {
      params.companyId = this.companyId;
    }
    !isNil(pageRequest.sortField) ? (params.sortField = pageRequest.sortField) : noop();
    if (!isNil(pageRequest.sortOrder)) {
      params.order = pageRequest.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequest.groupByField) ? (params.groupByField = pageRequest.groupByField) : noop();
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  getInstrumentsTableColumns = () => {
    let tableColumns = TableConfig.getInstrumentTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.INSTRUMENTS,
      tableColumns,
    );
  };

  public getActionInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/action/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getLoanInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/loan/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getBondInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/bond/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getObligationInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/obligation/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getInvestVehicleActionInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/invest-vehicle-action/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getGrantInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/grant/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getOffBalanceSheetInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/off-balance-sheet/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public updateActionInstrument(actionIntrument: ActionInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/action`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, actionIntrument, options);
  }

  public updateBondInstrument(bondIntrument: BondInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/bond`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, bondIntrument, options);
  }

  public updateLoanInstrument(loanIntrument: LoanInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/loan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, loanIntrument, options);
  }

  public updateObligationInstrument(obligationInstrumen: ObligationInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/obligation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, obligationInstrumen, options);
  }

  public updateInvestVehicleActionInstrument(
    InvestVehicleActionInstrument: InvestVehicleActionInstrument,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/invest-vehicle-action`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, InvestVehicleActionInstrument, options);
  }

  public updateGrantInstrument(grantInstrument: GrantInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/grant`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, grantInstrument, options);
  }

  public updateOffBalanceSheetInstrument(offBalanceSheetInstrument: OffBalanceSheetInstrument): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-instrument/off-balance-sheet`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<Observable<any>>(uri, offBalanceSheetInstrument, options);
  }

  public deleteInstrument = (instrumentId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/instrument-info/${instrumentId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  };
  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/instrument-info/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  };

  public getInstrumentsByCompanyID(companyID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/instrument-info/company/${companyID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}

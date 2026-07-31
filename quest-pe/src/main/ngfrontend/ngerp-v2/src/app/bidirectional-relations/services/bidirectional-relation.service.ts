import { Injectable, Type } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { BehaviorSubject, Observable } from 'rxjs';
import { BidirectionalRelation } from '../models/BidirectionalRelation';
import { PageQuery } from 'models-lib';
import { EntityRelatedDto } from '../models/EntityRelatedDto';
import { httpOptions } from '../../utils/models/http/httpOptions';
import { PipelineService } from '../../pipeline/services/pipeline.service';
import { switchMap } from 'rxjs/operators';
import { ContactService } from '../../crm-contact/services/contact.service';
import { DealService } from '../../deal/services/deal.service';
import { WindowConfig, WindowConfigService } from 'window-lib';
import { EntityComponentBuilderService } from '../../utils/services/entity-component-builder.service';

export interface EntityDetailsWindowConfig<T> {
  data: unknown;
  component: Type<T>;
  windowConfig: WindowConfig;
}

@Injectable({
  providedIn: 'root',
})
export class BidirectionalRelationService extends BaseHttpService {
  entityId = 0;
  investorEntityId = 0;
  isInvestor: boolean = false;
  filter: BehaviorSubject<any> = new BehaviorSubject({
    entityName: '',
    linkType: '',
    entityTypes: [],
    relationTypes: [],
  });

  constructor(
    private httpClient: HttpClient,
    private pipelineService: PipelineService,
    private contactService: ContactService,
    private dealService: DealService,
    private windowConfigService: WindowConfigService,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private translate: TranslateService,
  ) {
    super('');
  }

  public addRelation(relation: BidirectionalRelation): Observable<any> {
    let uri = `${this.baseResourceURI}/bidirectional-relations`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, relation, options);
  }

  public loadRelations(entityId: number): Observable<any> {
    this.entityId = entityId;
    this.investorEntityId = entityId;
    let uri = `${this.baseResourceURI}/bidirectional-relations/entity/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteRelation(relationId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/bidirectional-relations/${relationId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getRelationById(relationId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/bidirectional-relations/${relationId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getRelationByRevisionId(relationId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/bidirectional-relations/${relationId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  loadDynamicLinks = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let investor = '';
    if (this.isInvestor) investor = '/investor';
    let uri = `${this.baseResourceURI}/dynamic-links${investor}/page`;
    let options = { ...this.options };
    let params: any = {};
    params.entityId = this.entityId;
    params.investorId = this.investorEntityId;
    options.params = params;
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    return this.httpClient.post<any[]>(
      uri,
      {
        entityName: currentFilter.entityName,
        linkType: currentFilter.relationType,
        entityTypes:
          currentFilter.entityTypes == null ||
          (currentFilter.entityTypes != null && currentFilter.entityTypes.length == 0)
            ? null
            : this.filter.getValue().entityTypes,
        relationTypes: currentFilter.relationTypes,
      },
      options,
    );
  };

  getEntityRelated(dynamicLinkId: number, isBidirectional: boolean) {
    let uri = `${this.baseResourceURI}/dynamic-links/entity-related`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    params.dynamicLinkId = dynamicLinkId;
    params.isBidirectional = isBidirectional;
    return this.httpClient
      .get<EntityRelatedDto>(uri, options as httpOptions)
      .pipe(switchMap((res) => this.entityComponentBuilderService.buildEntityWindow(res)));
  }
  overrideEntityId(entityInvestorId: number) {
    this.entityId = entityInvestorId;
  }

  updateIsInvestorState(isInvestor: boolean) {
    this.isInvestor = isInvestor;
  }

  getAllDynamicLinksWithEntityId(entityId: number) {
    let uri = `${this.baseResourceURI}/dynamic-links/${this.entityId}`;
    let options = { ...this.options };
    return this.httpClient.get<any>(uri);
  }
}

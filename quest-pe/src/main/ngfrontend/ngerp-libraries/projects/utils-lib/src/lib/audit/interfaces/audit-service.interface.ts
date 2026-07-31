import { PageQuery } from 'models-lib';
import { Observable } from 'rxjs';

export interface AuditServiceInterface {
  componentByEntityMap: Map<string, any>;

  loadTeamDefinitionAuditPage(requestedPage: PageQuery): Observable<any>;
  loadWorkflowTeamDefinitionAuditPage(requestedPage: PageQuery): Observable<any>;
  setEntityName(entityName: string): void;
  setEntityId(entityId: number): void;
  loadAuditPage(requestedPage: PageQuery): Observable<any>;
  getDeletedEntities(requestedPage: PageQuery): Observable<any>;
  getDeletedEntity(entityName: string, entityId: number): Observable<any>;
}

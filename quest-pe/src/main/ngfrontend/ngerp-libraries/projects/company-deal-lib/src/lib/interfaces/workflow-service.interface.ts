import { Observable } from 'rxjs';

export interface WorkflowServiceInterface {
  getLastUsedCustomWorkflow(): Observable<any>;
  getLastCompanyStatusDefinitionByCustomWorkflow(customWorkflowId: number): Observable<any>;
  getCustomWorkflowByCompanyProfile(companyId): Observable<any>;
}

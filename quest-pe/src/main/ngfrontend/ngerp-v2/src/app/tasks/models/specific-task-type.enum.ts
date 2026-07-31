export enum SpecificTaskTypeEnum {
  DYNAMIC_VALIDATION_REQUEST = 'DYNAMIC_VALIDATION_REQUEST',
  DYNAMIC_MORE_INFORMATION_REQUEST = 'DYNAMIC_MORE_INFORMATION_REQUEST',
  MANUAL = 'MANUAL',
  DELETE = 'DELETE',
  RBAC = 'RBAC',
  DELIVERABLE_TASK_DISPATCH = 'DELIVERABLE_TASK_DISPATCH',
  DELIVERABLE_TASK_INSTANCE = 'DELIVERABLE_TASK_INSTANCE',
  DELIVERABLE_TASK_INSTANCE_VALIDATION = 'DELIVERABLE_TASK_INSTANCE_VALIDATION',
  UPLOAD_ARTIFACT_TASK = 'UPLOAD_ARTIFACT_TASK',
  VALIDATION_ARTIFACT_TASK = 'VALIDATION_ARTIFACT_TASK',
  VALIDATION_STEP_TASK = 'VALIDATION_STEP_TASK',
  UPDATE_DOCUMENT_REQUEST = 'UPDATE_DOCUMENT_REQUEST',
  UPDATE_DOCUMENT = 'UPDATE_DOCUMENT',
  FILL_MANDATORY_FIELDS_FORM_TASK = 'FILL_MANDATORY_FIELDS_FORM_TASK',
  VALIDATION_FORM_TASK = 'VALIDATION_FORM_TASK',
  CHECKLIST_TASK = 'CHECKLIST_TASK',
  VALIDATION_CHECKLIST_TASK = 'VALIDATION_CHECKLIST_TASK',
  MISSION_REQUEST_VALIDATION_TASK = 'MISSION_REQUEST_VALIDATION_TASK',
  EXPENSE_TASK = 'EXPENSE_TASK',
  GRANT_CHECKLIST_TASK = 'GRANT_CHECKLIST_TASK',
  GRANT_VALIDATION_TASK = 'GRANT_VALIDATION_TASK',
  GRANT_ORDER_GENERATION_TASK = 'GRANT_ORDER_GENERATION_TASK',
  GRANT_UPLOAD_DOCUMENT_TASK = 'GRANT_UPLOAD_DOCUMENT_TASK',
  DEAL_VALIDATION_TASK = 'DEAL_VALIDATION_TASK',
  DEAL_EVALUATION_TASK = 'DEAL_EVALUATION_TASK',
}

export namespace SpecificTaskTypeEnum {
  export function toString(type: SpecificTaskTypeEnum): string {
    switch (type) {
      case SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST:
        return 'Status Transition Validation Request';
      case SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST:
        return 'More Information Request';
      case SpecificTaskTypeEnum.MANUAL:
        return 'Manual Task';
      case SpecificTaskTypeEnum.RBAC:
        return 'Access Right Modification';
      case SpecificTaskTypeEnum.DELETE:
        return 'Deletion request';
      case SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK:
        return 'Upload Document(s)';
      case SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK:
        return 'Document(s) Validation';
      case SpecificTaskTypeEnum.VALIDATION_STEP_TASK:
        return 'Process Step Validation';
      case SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST:
        return 'Document Update Request';
      case SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH:
        return 'Deliverable Task Pre-Validation';
      case SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE:
        return 'Deliverable Task Validation';
      case SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION:
        return 'Deliverable Task Post-Validation';
      case SpecificTaskTypeEnum.UPDATE_DOCUMENT:
        return 'UPDATE DOCUMENT';
      case SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK:
        return ' Fill mandatory fields form';
      case SpecificTaskTypeEnum.VALIDATION_FORM_TASK:
        return 'Mandatory Fields Form Validation ';
      case SpecificTaskTypeEnum.CHECKLIST_TASK:
        return 'Checklist ';
      case SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK:
        return 'Checklist Validation';
      case SpecificTaskTypeEnum.GRANT_CHECKLIST_TASK:
        return 'Checklist des Documents';
      case SpecificTaskTypeEnum.GRANT_VALIDATION_TASK:
        return 'Validation';
      case SpecificTaskTypeEnum.GRANT_ORDER_GENERATION_TASK:
        return "Generation de l'Ordre de Virement";
      case SpecificTaskTypeEnum.GRANT_UPLOAD_DOCUMENT_TASK:
        return 'Importation des Documents';
      case SpecificTaskTypeEnum.DEAL_VALIDATION_TASK:
        return 'Opportunity Task Validation';
      case SpecificTaskTypeEnum.DEAL_EVALUATION_TASK:
        return 'Opportunity Task Evaluation';
      case SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK:
        return 'Mission Request Validation';
      default:
        return 'Unknown Task';
    }
  }
}

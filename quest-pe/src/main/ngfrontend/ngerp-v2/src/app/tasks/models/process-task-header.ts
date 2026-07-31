export class ProcessTaskHeader {
  deal: string;
  process: string;
  step: string;
  artifact: string;
  uploadArtifactTaskIdList: number[];
  validationArtifactTaskId: number;
  document: any;
  validated: Boolean;
  validationStepTaskId: number;
  editDocumentTaskId: number;

  constructor() {}
}

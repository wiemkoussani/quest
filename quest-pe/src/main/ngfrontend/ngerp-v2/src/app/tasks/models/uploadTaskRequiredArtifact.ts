import { UploadArtifactTaskBody } from './upload-artifact-task-body';

export class UploadTaskRequiredArtifact {
  dealId: number;
  teamMemberInstanceId: number;
  dealName: string;
  processName: string;
  processDescription: string;
  stepName: string;
  stepDescription: string;
  currentStepRank: number;
  totalProcessStep: number;
  artifactToUploadList: UploadArtifactTaskBody[];
  constructor() {
    this.artifactToUploadList = [];
  }
}

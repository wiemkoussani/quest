export class UploadArtifactTaskBody {
  uploadArtifactTaskId: number;
  name: string;
  required: boolean;
  documentDtoList: any[];
  comment: any;
  isSkipped: boolean = false;
  reasonOfRejection: string;
}

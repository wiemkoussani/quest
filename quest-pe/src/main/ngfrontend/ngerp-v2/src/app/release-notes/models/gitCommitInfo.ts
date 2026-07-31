import { GItCommitTypeEnum } from './GItCommitTypeEnum';

export class GitCommitInfo {
  id: number;
  commitUsername: string;
  commitIdAbbrev: string;
  commitId: string;
  commitMessageShort: string;
  commitUserEmail: string;
  commitTime: Date;
  commitMessageFull: string;
  remoteOriginURl: string;
  title: string;
  description: string;
  visibleForClient: boolean;
  type: string;
}

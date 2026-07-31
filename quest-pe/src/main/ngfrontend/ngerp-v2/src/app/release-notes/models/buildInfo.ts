import { GitCommitInfo } from './gitCommitInfo';

export class BuildInfo {
  id: number;
  tags: string;
  closestTagCommitCount: string;
  buildVersion: string;
  branch: string;
  buildHost: string;
  buildUserEmail: string;
  buildTime: Date;
  buildUsername: string;
  closestTagName: string;
  isDirty: boolean;
  commits: GitCommitInfo[] = [];
  title: string;
  description: string;

  visibleForClient: boolean;
}

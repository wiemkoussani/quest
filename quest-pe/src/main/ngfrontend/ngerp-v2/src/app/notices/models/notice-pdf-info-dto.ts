export class NoticePDFInfoDto {
  investorId: number;
  noticeId: number;
  type: string;
  issueDate: Date;
  totalCommitments: number;
  fundId: number;
  isGlobal: boolean;

  constructor(isGlobal?: boolean, noticeId?: number, issueDate?: Date) {
    this.noticeId = noticeId || undefined;
    this.issueDate = issueDate || undefined;
    this.isGlobal = isGlobal || false;
  }
}

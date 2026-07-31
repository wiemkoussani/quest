import { BatchMailReporter } from 'src/app/user-management/models/batchMailReporter';

export class MassMailInfo {
  id: number;
  contactId: number;
  jobId: number;
  emailAddress: string;
  batchMailReporter: BatchMailReporter;

  constructor() {}
}

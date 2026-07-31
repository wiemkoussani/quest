import { MailObject } from './MailObject';

import { MailReporter } from './MailReporter';
export class MailHistory {
  calledClass: string;
  executionDate: Date;
  id: number;
  mailObject: MailObject;
  mailReporter: MailReporter;
}

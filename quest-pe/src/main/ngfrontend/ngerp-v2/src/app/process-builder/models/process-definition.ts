import { ProcessStep } from './process-step';
import { CustomWorkflow } from 'models-lib';

export class ProcessDefinition {
  id: number;
  name: string;
  description: string;
  workflow: CustomWorkflow;
  processStepList: ProcessStep[];
  constructor() {
    this.id = null;
    this.name = '';
    this.description = '';
    this.processStepList = [];
    this.workflow = null;
  }
}

import { Activity, AfricinvestEntity, AIUser } from 'models-lib';

export class FollowUp {
  id: number;

  activity: Activity;

  relatedTo: AfricinvestEntity[] = [];

  name: string;

  description: string;

  dueDate: Date;

  status: any;

  responsibles: AIUser[] = [];
  documents: any[] = [];
  generateTask: boolean;
}

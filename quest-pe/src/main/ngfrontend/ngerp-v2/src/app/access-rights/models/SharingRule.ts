import { AIUser, Rule, AfricinvestEntity, Deal } from 'models-lib';
import { Privilege } from './privilege';
import { ARModule } from './module';

export class SharingRule {
  id: number;
  name: string;
  description: String;

  userSet: Set<AIUser>;

  privilege: Privilege = new Privilege();

  userRule: Rule;

  entityRule: Rule;

  module: ARModule;

  entitySet: Set<AfricinvestEntity>;

  dealSet: Set<Deal>;
}

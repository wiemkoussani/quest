export class EntityJointsValidationResult {
  deletable: boolean;
  conflictedJointsEntityNames: string[] = [];

  constructor() {}
}

export class InfrastructureExpenses {
  id: number;
  totalAmountOfInfrastructureWorks: number = 0;
  governmentCoverageOfInfrastructureExpenses: number = 0;
  percentage: number = 0;
  grantToBeAwarded: number = 0;
  maximumAmount: number = 0;

  public static create(entity: InfrastructureExpenses) {
    let infrastructureExpenses: InfrastructureExpenses = new InfrastructureExpenses();
    infrastructureExpenses.id = entity?.id;
    infrastructureExpenses.totalAmountOfInfrastructureWorks = entity?.totalAmountOfInfrastructureWorks ?? 0;
    infrastructureExpenses.governmentCoverageOfInfrastructureExpenses =
      entity?.governmentCoverageOfInfrastructureExpenses ?? 0;
    infrastructureExpenses.percentage = entity?.percentage ?? 0;
    infrastructureExpenses.grantToBeAwarded = entity?.grantToBeAwarded ?? 0;
    infrastructureExpenses.maximumAmount = entity?.maximumAmount ?? 0;
    return infrastructureExpenses;
  }
}

export class BoardReps {
  nbOfBoardSeats: number;
  totalNbOfSeats: number;
  boardRepsLeads: string;
  boardRepsBackups: string;
  boardRepDealTeams: Map<string, any[]>;
  boardRepDealTeamRoles: any[] = [];
  boardRepDealTeamMembers: any[] = [];
  constructor() {}

  convert(data: any) {
    this.nbOfBoardSeats = data.nbOfBoardSeats;
    this.totalNbOfSeats = data.totalNbOfSeats;
    this.boardRepsLeads = data.boardRepsLeads;
    this.boardRepsBackups = data.boardRepsBackups;
    this.boardRepDealTeamRoles = [];
    this.boardRepDealTeamMembers = [];
    this.boardRepDealTeams = data.boardRepDealTeams;
    Object.keys(data.boardRepDealTeams).forEach((role) => {
      this.boardRepDealTeamRoles.push(role);
      data.boardRepDealTeams[role].map((member) => {
        let name;
        if (
          data.boardRepDealTeams[role].length > 1 &&
          data.boardRepDealTeams[role].indexOf(member) != data.boardRepDealTeams[role].length - 1
        ) {
          name = `${member.firstName} ${member.lastName}, `;
          this.boardRepDealTeamMembers.push(name);
        } else {
          name = `${member.firstName} ${member.lastName}`;
          this.boardRepDealTeamMembers.push(name);
        }
      });
      data.boardRepDealTeams[role] = [];
      this.boardRepDealTeamMembers.map((member) => data.boardRepDealTeams[role].push(member));
      this.boardRepDealTeamMembers = [];
    });
  }
}

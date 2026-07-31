export class DisplayActivity {
  activity: any;
  internalParticipantsNames: string = '';
  externalParticipantsNames: string = '';
  relatedToNames: string = '';

  constructor() {}

  convertToDisplayActivity(activity: any) {
    this.activity = activity;
    activity.internalParticipants.map((ip) => {
      let ipName = `${ip.firstName} ${ip.lastName}.` + `\n`;
      this.internalParticipantsNames += ipName;
    });
    activity.externalParticipants.map((ep) => {
      let epName = `${ep.firstName} ${ep.lastName}.` + `\n`;
      this.externalParticipantsNames += epName;
    });
    activity.relatedTo.map((r) => {
      let rName = `${r.name}.` + `\n`;
      this.relatedToNames += rName;
    });
  }
}

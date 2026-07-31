import { CommitteeMeetingModule } from './committee-meeting.module';

describe('CommitteeMeetingModule', () => {
  let committeeMeetingModule: CommitteeMeetingModule;

  beforeEach(() => {
    committeeMeetingModule = new CommitteeMeetingModule();
  });

  it('should create an instance', () => {
    expect(committeeMeetingModule).to.exist;
  });
});

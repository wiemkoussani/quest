import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCommitteeParticipantComponent } from './add-committee-participant.component';

describe('AddCommitteeParticipantComponent', () => {
  let component: AddCommitteeParticipantComponent;
  let fixture: ComponentFixture<AddCommitteeParticipantComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddCommitteeParticipantComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCommitteeParticipantComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

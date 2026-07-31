import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { CommitteeFollowUpTopicComponent } from './committee-follow-up-topic.component';

describe('CommitteeFollowUpTopicComponent', () => {
  let component: CommitteeFollowUpTopicComponent;
  let fixture: ComponentFixture<CommitteeFollowUpTopicComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [CommitteeFollowUpTopicComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommitteeFollowUpTopicComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

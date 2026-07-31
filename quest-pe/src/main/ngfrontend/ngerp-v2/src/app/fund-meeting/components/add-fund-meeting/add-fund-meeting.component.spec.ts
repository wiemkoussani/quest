import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddFundMeetingComponent } from './add-fund-meeting.component';

describe('AddFundMeetingComponent', () => {
  let component: AddFundMeetingComponent;
  let fixture: ComponentFixture<AddFundMeetingComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddFundMeetingComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddFundMeetingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

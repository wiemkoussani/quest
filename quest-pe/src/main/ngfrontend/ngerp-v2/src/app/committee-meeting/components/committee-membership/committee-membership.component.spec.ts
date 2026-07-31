import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CommitteeMembershipComponent } from './committee-membership.component';

describe('CommitteeMembershipComponent', () => {
  let component: CommitteeMembershipComponent;
  let fixture: ComponentFixture<CommitteeMembershipComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CommitteeMembershipComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommitteeMembershipComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { GovernanceCommitteeComponent } from './governance-committee.component';

describe('GovernanceCommitteeComponent', () => {
  let component: GovernanceCommitteeComponent;
  let fixture: ComponentFixture<GovernanceCommitteeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [GovernanceCommitteeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GovernanceCommitteeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ShareholdingGovernanceOverviewComponent } from './shareholding-governance-overview.component';

describe('ShareholdingGovernanceOverviewComponent', () => {
  let component: ShareholdingGovernanceOverviewComponent;
  let fixture: ComponentFixture<ShareholdingGovernanceOverviewComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ShareholdingGovernanceOverviewComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ShareholdingGovernanceOverviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

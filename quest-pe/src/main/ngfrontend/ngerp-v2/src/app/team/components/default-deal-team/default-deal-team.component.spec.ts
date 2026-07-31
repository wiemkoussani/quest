import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DefaultDealTeamComponent } from './default-deal-team.component';

describe('DefaultDealTeamComponent', () => {
  let component: DefaultDealTeamComponent;
  let fixture: ComponentFixture<DefaultDealTeamComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DefaultDealTeamComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DefaultDealTeamComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

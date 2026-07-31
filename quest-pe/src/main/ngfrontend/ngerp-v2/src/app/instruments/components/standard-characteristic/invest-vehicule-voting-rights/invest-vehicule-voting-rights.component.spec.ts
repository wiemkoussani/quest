import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestVehiculeVotingRightsComponent } from './invest-vehicule-voting-rights.component';

describe('InvestVehiculeVotingRightsComponent', () => {
  let component: InvestVehiculeVotingRightsComponent;
  let fixture: ComponentFixture<InvestVehiculeVotingRightsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InvestVehiculeVotingRightsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestVehiculeVotingRightsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

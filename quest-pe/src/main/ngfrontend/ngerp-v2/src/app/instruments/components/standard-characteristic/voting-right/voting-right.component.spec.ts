import { ComponentFixture, TestBed } from '@angular/core/testing';

import { VotingRightComponent } from './voting-right.component';

describe('VotingRightComponent', () => {
  let component: VotingRightComponent;
  let fixture: ComponentFixture<VotingRightComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [VotingRightComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(VotingRightComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

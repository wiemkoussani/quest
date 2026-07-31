import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { OtherTeamComponent } from './other-team.component';

describe('OtherTeamComponent', () => {
  let component: OtherTeamComponent;
  let fixture: ComponentFixture<OtherTeamComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [OtherTeamComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherTeamComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

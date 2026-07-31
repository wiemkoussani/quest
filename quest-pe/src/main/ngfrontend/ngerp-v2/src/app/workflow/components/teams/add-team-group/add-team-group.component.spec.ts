import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddTeamGroupComponent } from './add-team-group.component';

describe('AddTeamGroupComponent', () => {
  let component: AddTeamGroupComponent;
  let fixture: ComponentFixture<AddTeamGroupComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddTeamGroupComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddTeamGroupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

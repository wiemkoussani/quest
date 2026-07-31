import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddOtherTeamComponent } from './add-other-team.component';

describe('AddOtherTeamComponent', () => {
  let component: AddOtherTeamComponent;
  let fixture: ComponentFixture<AddOtherTeamComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddOtherTeamComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddOtherTeamComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

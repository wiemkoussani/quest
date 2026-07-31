import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AlterTeamMemberComponent } from './alter-team-member.component';

describe('AlterTeamMemberComponent', () => {
  let component: AlterTeamMemberComponent;
  let fixture: ComponentFixture<AlterTeamMemberComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AlterTeamMemberComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AlterTeamMemberComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

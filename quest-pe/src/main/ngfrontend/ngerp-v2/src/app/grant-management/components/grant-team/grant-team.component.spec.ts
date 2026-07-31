import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantTeamComponent } from './grant-team.component';

describe('GrantTeamComponent', () => {
  let component: GrantTeamComponent;
  let fixture: ComponentFixture<GrantTeamComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantTeamComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantTeamComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionAdvanceListComponent } from './mission-advance-list.component';

describe('MissionAdvanceListComponent', () => {
  let component: MissionAdvanceListComponent;
  let fixture: ComponentFixture<MissionAdvanceListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionAdvanceListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionAdvanceListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

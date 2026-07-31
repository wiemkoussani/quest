import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionRequestWindowComponent } from './mission-request-window.component';

describe('MissionRequestWindowComponent', () => {
  let component: MissionRequestWindowComponent;
  let fixture: ComponentFixture<MissionRequestWindowComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionRequestWindowComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionRequestWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

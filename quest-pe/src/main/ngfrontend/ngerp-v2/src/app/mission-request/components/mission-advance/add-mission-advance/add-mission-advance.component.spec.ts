import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddMissionAdvanceComponent } from './add-mission-advance.component';

describe('AddMissionAdvanceComponent', () => {
  let component: AddMissionAdvanceComponent;
  let fixture: ComponentFixture<AddMissionAdvanceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddMissionAdvanceComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddMissionAdvanceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

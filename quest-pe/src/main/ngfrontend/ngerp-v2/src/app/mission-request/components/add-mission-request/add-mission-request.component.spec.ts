import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddMissionRequestComponent } from './add-mission-request.component';

describe('AddMissionRequestComponent', () => {
  let component: AddMissionRequestComponent;
  let fixture: ComponentFixture<AddMissionRequestComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddMissionRequestComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddMissionRequestComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

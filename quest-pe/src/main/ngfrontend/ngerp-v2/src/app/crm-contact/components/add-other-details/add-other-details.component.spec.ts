import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddOtherDetailsComponent } from './add-other-details.component';

describe('AddOtherDetailsComponent', () => {
  let component: AddOtherDetailsComponent;
  let fixture: ComponentFixture<AddOtherDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddOtherDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddOtherDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

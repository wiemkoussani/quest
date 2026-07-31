import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FieldsetEditWindowComponent } from './fieldset-edit-window.component';

describe('FieldsetEditWindowComponent', () => {
  let component: FieldsetEditWindowComponent;
  let fixture: ComponentFixture<FieldsetEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FieldsetEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FieldsetEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

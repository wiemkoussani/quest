import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EditValidatorsComponent } from './edit-validators.component';

describe('EditValidatorsComponent', () => {
  let component: EditValidatorsComponent;
  let fixture: ComponentFixture<EditValidatorsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EditValidatorsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditValidatorsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditMainTermsComponent } from './edit-main-terms.component';

describe('EditMainTermsComponent', () => {
  let component: EditMainTermsComponent;
  let fixture: ComponentFixture<EditMainTermsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditMainTermsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditMainTermsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

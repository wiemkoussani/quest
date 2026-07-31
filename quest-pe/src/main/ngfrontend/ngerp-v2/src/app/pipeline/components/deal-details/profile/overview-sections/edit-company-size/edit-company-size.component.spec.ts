import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditCompanySizeComponent } from './edit-company-size.component';

describe('EditCompanySizeComponent', () => {
  let component: EditCompanySizeComponent;
  let fixture: ComponentFixture<EditCompanySizeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditCompanySizeComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditCompanySizeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

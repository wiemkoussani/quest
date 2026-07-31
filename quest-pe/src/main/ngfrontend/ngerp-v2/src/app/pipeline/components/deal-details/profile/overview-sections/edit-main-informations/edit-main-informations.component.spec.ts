import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditMainInformationsComponent } from './edit-main-informations.component';

describe('EditMainInformationsComponent', () => {
  let component: EditMainInformationsComponent;
  let fixture: ComponentFixture<EditMainInformationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditMainInformationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditMainInformationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

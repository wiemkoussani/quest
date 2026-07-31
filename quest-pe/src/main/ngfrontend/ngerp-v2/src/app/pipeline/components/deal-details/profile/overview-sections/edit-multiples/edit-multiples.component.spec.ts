import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditMultiplesComponent } from './edit-multiples.component';

describe('EditMultiplesComponent', () => {
  let component: EditMultiplesComponent;
  let fixture: ComponentFixture<EditMultiplesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditMultiplesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditMultiplesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

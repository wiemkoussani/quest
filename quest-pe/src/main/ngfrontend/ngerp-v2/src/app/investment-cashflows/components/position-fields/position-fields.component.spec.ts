import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PositionFieldsComponent } from './position-fields.component';

describe('PositionFieldsComponent', () => {
  let component: PositionFieldsComponent;
  let fixture: ComponentFixture<PositionFieldsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PositionFieldsComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PositionFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

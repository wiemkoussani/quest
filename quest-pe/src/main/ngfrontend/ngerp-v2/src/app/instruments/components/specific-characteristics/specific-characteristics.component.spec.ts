import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SpecificCharacteristicsComponent } from './specific-characteristics.component';

describe('SpecificCharacteristicsComponent', () => {
  let component: SpecificCharacteristicsComponent;
  let fixture: ComponentFixture<SpecificCharacteristicsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SpecificCharacteristicsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SpecificCharacteristicsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

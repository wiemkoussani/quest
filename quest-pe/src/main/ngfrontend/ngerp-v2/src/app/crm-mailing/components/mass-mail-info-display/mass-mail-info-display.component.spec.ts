import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MassMailInfoDisplayComponent } from './mass-mail-info-display.component';

describe('MassMailInfoDisplayComponent', () => {
  let component: MassMailInfoDisplayComponent;
  let fixture: ComponentFixture<MassMailInfoDisplayComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MassMailInfoDisplayComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MassMailInfoDisplayComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

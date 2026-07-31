import { ComponentFixture, TestBed } from '@angular/core/testing';

import { KeyDateComponent } from './key-date.component';

describe('KeyDateComponent', () => {
  let component: KeyDateComponent;
  let fixture: ComponentFixture<KeyDateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [KeyDateComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(KeyDateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PowerBiConfigComponent } from './power-bi-config.component';

describe('PowerBiConfigComponent', () => {
  let component: PowerBiConfigComponent;
  let fixture: ComponentFixture<PowerBiConfigComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PowerBiConfigComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PowerBiConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

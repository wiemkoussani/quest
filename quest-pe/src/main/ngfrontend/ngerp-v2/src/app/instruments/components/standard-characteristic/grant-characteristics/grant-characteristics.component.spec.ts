import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantCharacteristicsComponent } from './grant-characteristics.component';

describe('GrantCharacteristicsComponent', () => {
  let component: GrantCharacteristicsComponent;
  let fixture: ComponentFixture<GrantCharacteristicsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantCharacteristicsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantCharacteristicsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

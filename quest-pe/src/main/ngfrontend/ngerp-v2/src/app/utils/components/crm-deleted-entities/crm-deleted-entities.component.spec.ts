import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CrmDeletedEntitiesComponent } from './crm-deleted-entities.component';

describe('CrmDeletedEntitiesComponent', () => {
  let component: CrmDeletedEntitiesComponent;
  let fixture: ComponentFixture<CrmDeletedEntitiesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CrmDeletedEntitiesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CrmDeletedEntitiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

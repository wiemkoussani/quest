import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantImportHistoryComponent } from './grant-import-history.component';

describe('GrantImportHistoryComponent', () => {
  let component: GrantImportHistoryComponent;
  let fixture: ComponentFixture<GrantImportHistoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantImportHistoryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantImportHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

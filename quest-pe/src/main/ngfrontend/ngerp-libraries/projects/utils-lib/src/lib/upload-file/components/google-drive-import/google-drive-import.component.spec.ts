import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GoogleDriveImportComponent } from './google-drive-import.component';

describe('GoogleDriveImportComponent', () => {
  let component: GoogleDriveImportComponent;
  let fixture: ComponentFixture<GoogleDriveImportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ GoogleDriveImportComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GoogleDriveImportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});

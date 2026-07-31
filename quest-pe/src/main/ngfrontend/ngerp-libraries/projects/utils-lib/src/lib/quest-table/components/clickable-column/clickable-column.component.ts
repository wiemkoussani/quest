import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TranslateUtilService } from '../../../services/translate/translate-util.service';

@Component({
  selector: 'app-clickable-column',
  templateUrl: './clickable-column.component.html',
  styleUrls: ['./clickable-column.component.css'],
})
export class ClickableColumnComponent implements OnInit {
  @Input() entityName: string;
  @Input() isIconAppear: boolean = true;
  @Output() iconClick = new EventEmitter();
  @Input() styleClass = '';

  public translatedKeyBeforeEntityName = '';

  private readonly keyBeforeEntityName = 'TABLE.CLICKABLE_COLUMNS.BEFORE_ENTITY';

  public isMoseEnter = false;

  constructor(private translateUtilService: TranslateUtilService) {}

  ngOnInit(): void {
    this.translateUtilService.safeTranslate(this.keyBeforeEntityName).subscribe((translatedEntityName) => {
      this.translatedKeyBeforeEntityName = translatedEntityName;
    });
    this.translateUtilService.safeTranslate(this.entityName).subscribe((translatedEntityName) => {
      this.entityName = translatedEntityName;
    });
  }
}

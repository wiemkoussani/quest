import { Component, Input, OnInit, Output, VERSION, EventEmitter, ViewChildren, QueryList } from '@angular/core';
import { UntypedFormBuilder, FormControl, FormGroup } from '@angular/forms';
import { NotificationStatusEnum, UserManagement, AIUser, MessageDocument } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UsersService } from 'src/app/user-management/services/users.services';
import { Comment } from '../../models/comment';
import { CommentService } from '../../services/comment.service';
import Tribute from 'tributejs';
import { FroalaEditorDirective } from 'angular-froala-wysiwyg';

@Component({
  selector: 'app-add-comment',
  templateUrl: './add-comment.component.html',
  styleUrls: ['./add-comment.component.css'],
})
export class AddCommentComponent implements OnInit {
  @Input() post: any;
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  @ViewChildren(FroalaEditorDirective) froalaEditors: QueryList<any>;

  name = `Angular ${VERSION.major}`;
  obj = {};
  froalaOptions: Object;
  documents: any[] = [];
  userNames: any[] = [];
  comment: Comment = new Comment();
  currentUser: AIUser;
  form = new FormGroup({
    formModel: new FormControl(),
  });
  users: UserManagement[] = [];
  tribute: Tribute<any>;
  selectedItems: any[] = [];

  constructor(
    private formBuilder: UntypedFormBuilder,
    private usersService: UsersService,
    private commentService: CommentService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    this.getCommentFromDataInout();
    this.getCurrentUser();
    this.getUsers();
    this.initializeFroalaOptions();
    this.setDocuments();
  }

  getCommentFromDataInout() {
    if (this.data.comment != null && !this.data.isComment) this.comment = this.data.comment;
    else this.comment = new Comment();
  }

  getCurrentUser() {
    this.usersService.getUser().subscribe((res) => {
      this.currentUser = res;
    });
  }

  getUsers() {
    this.commentService.getUsers().subscribe((res) => {
      this.users = res;
      this.users.forEach((member) => {
        this.userNames.push({
          key: `${member.firstName} ${member.lastName}`,
          value: `${member.firstName} ${member.lastName}`,
          id: member.id,
        });
      });
    });
  }

  initializeFroalaOptions() {
    let self = this;
    this.tribute = new Tribute({
      values: this.userNames,
      selectTemplate(item) {
        self.selectedItems.push(item.original);
        return `<span class="fr-deletable fr-tribute" contenteditable="false" style="background-color:gray">@${item.original.key}</a><a style="display: none">${item.original.id}</a></span>`;
      },
      menuItemTemplate(item) {
        return item.string;
      },
    });
    this.froalaOptions = {
      heightMin: 100,
      heightMax: 100,
      toolbarButtons: [
        'bold',
        'italic',
        'underline',
        'strikeThrough',
        '|',
        'embedly',
        'insertLink',
        'insertTable',
        'quickInsert',
        '|',
        'emoticons',
        'specialCharacters',
        'insertHR',
        'selectAll',
        'clearFormatting',
        '|',
        'spellChecker',
        'html',
        '|',
        'undo',
        'redo',
      ],
      quickInsertTags: [''],
      key: '8SXSJ1LHAFJVCXCLS==',
      placeholderText: 'New Message',
      events: {
        'froalaEditor.initialized'(e, editor) {
          self.tribute.attach(editor.el);
          document.getElementById('froala-editor').addEventListener('tribute-replaced', (e) => {});
          editor.events.on(
            'keydown',
            (e) => {
              if (e.which == 13 && self.tribute.isActive) {
                return false;
              }
            },
            true,
          );
        },
      },
    };
  }

  cancel() {
    this.closeEvent.emit();
  }

  async saveComment() {
    try {
      let createComment: any;
      this.comment.author = this.currentUser;
      this.comment.selectedMentionUser = this.selectedItems;
      this.comment.documents = this.documents.map((document) => new MessageDocument(document));

      if (this.data.isComment) {
        this.data.comment.replies.push(this.comment);
        createComment = () => {
          return this.commentService.createComment(this.data.post.id, this.data.comment).toPromise();
        };
      } else {
        createComment = () => {
          return this.commentService.createComment(this.data.post.id, this.comment).toPromise();
        };
      }

      const handleSuccess = () => {
        this.dataChangeEvent.emit(data);
        this.comment = new Comment();
      };

      const data = await createComment();
      handleSuccess();
    } catch (error) {
      console.log(error);
    }
  }
  setDocuments() {
    if (this.comment?.documents?.length > 0) {
      this.documents = this.comment.documents.map((doc) => doc.document);
    }
  }
}

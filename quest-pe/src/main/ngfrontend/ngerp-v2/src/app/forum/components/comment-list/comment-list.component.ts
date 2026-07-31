import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { UserManagement, MessageDocument } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ConfirmationDialogService, INTRO_CONFIG_MEDIA, WindowConfigService, WindowService } from 'window-lib';
import { DocumentPreviewComponent, LARGE, TableDirective } from 'utils-lib';
import { ADD_ANSWER_CONFIG } from '../../forum.config';
import { Comment } from '../../models/comment';
import { CommentService } from '../../services/comment.service';
import { UploadService } from '../../../utils/services/upload.service';
import { saveAs } from 'file-saver';
import { MenuItem } from 'primeng/api';
import { CommentReaction } from '../../models/CommentReaction';
import Tribute from 'tributejs';
import { PostService } from '../../services/post.service';
import { Post } from '../../models/post';
import { AddPostComponent } from '../add-post/add-post.component';
import { AddCommentComponent } from '../add-comment/add-comment.component';
import { noop } from 'rxjs';
import { UsersService } from '../../../user-management/services/users.services';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-comment-list',
  templateUrl: './comment-list.component.html',
  styleUrls: ['./comment-list.component.css'],
})
export class CommentListComponent implements OnInit {
  @Input() data: any;

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Output() onDocumentDelete = new EventEmitter<any>();

  obj = {};
  userNames: any[] = [];
  selectedComment: any;
  posts: Post[];
  commentReaction: CommentReaction = new CommentReaction();
  emojis: MenuItem[];
  replyOptions: MenuItem[];
  postOptions: MenuItem[];
  commentOptions: MenuItem[];
  comments: Comment[];
  documents: any[] = [];
  froalaOptions: Object;
  currentUser: UserManagement = new UserManagement();
  selectedItems: any[] = [];
  users: UserManagement[] = [];
  comment: Comment = new Comment();
  post: any;
  form = new FormGroup({
    formModel: new FormControl(),
  });
  tableDirective: TableDirective;
  tribute: Tribute<any>;
  deletedDocs: any[] = [];
  isCurrentUserFollowing: boolean;
  translationData: any;

  constructor(
    private commentService: CommentService,
    private windowService: WindowService,
    private uploadService: UploadService,
    private postService: PostService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private usersService: UsersService,
    private translationService: TranslateService,
  ) {}

  ngOnInit() {
    this.getTranslation();
    this.getUsers();
    this.getPostFromInputData();
    this.getPostDocument();
    this.getCurrentUser();
    this.getComments();
    this.initializeFroalaOptions();
    this.initializeOptions();
    this.initializeEmojisMenu();
  }

  getTranslation() {
    this.translationService.get('FORUM').subscribe((res) => {
      this.translationData = res;
    });
  }

  getUsers() {
    this.commentService.getUsers().subscribe((res) => {
      this.users = res;
      this.getUserNames();
    });
  }

  getPostFromInputData() {
    this.post = this.data.post;
    this.isCurrentUserFollowing = this.post.currentUserFollowing;
  }

  updateFollowStatus() {
    this.isCurrentUserFollowing = !this.isCurrentUserFollowing;
    this.postService.updateFollowStatus(this.currentUser.id, this.post.id).subscribe();
  }

  getUserNames() {
    this.users.forEach((member) => {
      this.userNames.push({
        key: `${member.firstName} ${member.lastName}`,
        value: `${member.firstName} ${member.lastName}`,
        id: member.id,
      });
    });
  }

  initializeEmojisMenu() {
    this.emojis = [
      {
        icon: 'fa fa-thumbs-up fa-1x',
        command: () => {
          this.saveReaction('Like');
        },
      },
      {
        icon: 'fa fa-heart fa-1x',
        command: () => {
          this.saveReaction('Heart');
        },
      },
      {
        icon: 'fa fa-check fa-1x',
        command: () => {
          this.saveReaction('Check');
        },
      },
      {
        icon: 'fa fa-smile-o fa-1x',
        command: () => {
          this.saveReaction('Smile');
        },
      },
      {
        icon: 'far fa-laugh fa-1x',
        command: () => {
          this.saveReaction('Laugh');
        },
      },
      {
        icon: 'fa fa-meh-o fa-1x',
        command: () => {
          this.saveReaction('Unsatisfied');
        },
      },
      {
        icon: 'fa fa-frown-o fa-1x',
        command: () => {
          this.saveReaction('Sad');
        },
      },
    ];
  }

  initializeOptions() {
    this.postOptions = [
      {
        icon: 'pi pi-cog',
        items: [
          {
            icon: 'pi pi-pencil',
            label: this.translationData.EDIT_POST,
            command: () => {
              this.editPost();
            },
          },
          {
            icon: 'pi pi-trash',
            label: this.translationData.DELETE_POST,
            command: () => {
              this.deletePost();
            },
          },
        ],
      },
    ];
  }

  getReplyOptions(reply: any) {
    this.getSelectedComment(reply);
    if (this.selectedComment.author && this.currentUser.id == this.selectedComment.author.id) {
      this.replyOptions = [
        {
          icon: 'pi pi-cog',
          label: this.translationData.MODIFY_COMMENT,
          command: () => {
            this.editComment(this.selectedComment);
          },
        },
        {
          icon: 'pi pi-trash',
          label: this.translationData.DELETE_COMMENT,
          command: () => {
            this.deleteComment();
          },
        },
      ];
    } else {
      this.replyOptions = [];
    }
  }

  getOtherOptions(comment: any) {
    this.getSelectedComment(comment);
    this.getCommentOptions();
  }

  getCommentOptions() {
    this.commentOptions = [
      {
        icon: 'pi pi-comments',
        label: this.translationData.REPLY_COMMENT,
        command: () => {
          this.addComment(true);
        },
      },
    ];
    if (this.selectedComment.author && this.currentUser.id == this.selectedComment.author.id) {
      this.commentOptions.push({
        icon: 'pi pi-cog',
        label: this.translationData.MODIFY_COMMENT,
        command: () => {
          this.editComment(this.selectedComment);
        },
      });
      this.commentOptions.push({
        icon: 'pi pi-trash',
        label: this.translationData.DELETE_COMMENT,
        command: () => {
          this.deleteComment();
        },
      });
    }
  }

  getComments() {
    this.commentService.findByPostId(this.post.id).subscribe((comments) => {
      this.comments = comments;
      this.sortCommentsByCreationDate();
      for (let comment of this.comments) {
        this.setCommentDocuments(comment);
        this.setRepliesDocuments(comment.replies);
      }
    });
  }

  async setCommentDocuments(comment) {
    if (comment.documents != null) {
      for (let messageDocument of comment.documents) {
        await this.downloadAndSetBlobPath(messageDocument.document);
      }
    }

    if (comment.author.image != null && comment.author.id != this.post.author.id) {
      await this.downloadAndSetBlobPath(comment.author.image);
    } else if (this.post.author.id == comment.author.id) {
      comment.author.image.blobPath = this.post.author.image.blobPath;
    }
  }

  async setRepliesDocuments(replies) {
    if (replies != undefined && replies.length > 0) {
      for (let reply of replies) {
        if (reply.author.image != null && reply.author.id != this.post.author.id) {
          await this.downloadAndSetBlobPath(reply.author.image);
        } else if (this.post.author.id == reply.author.id) {
          reply.author.image.blobPath = this.post.author.image.blobPath;
        }

        if (reply.documents.length > 0) {
          for (let messageDocument of reply.documents) {
            await this.downloadAndSetBlobPath(messageDocument.document);
          }
        }
      }
    }
  }

  async downloadAndSetBlobPath(document) {
    if (document != undefined) {
      const img = await this.uploadService.downloadFile(document.id).toPromise();
      let reader = new FileReader();
      reader.addEventListener('load', () => {
        document.blobPath = reader.result as string;
      });
      reader.readAsDataURL(img);
    }
  }

  getCurrentUser() {
    this.usersService.getUser().subscribe(async (data) => {
      this.currentUser = data;
      if (this.currentUser.imageDto != null) {
        this.downloadAndSetBlobPath(this.currentUser.imageDto);
      }
    });
  }

  addComment(resp: any) {
    const data = {
      comment: this.selectedComment,
      post: this.data.post,
      isComment: !!resp,
    };
    const windowConfig = this.windowConfigService.createConfig(ADD_ANSWER_CONFIG, 'Add');
    this.windowService.openWindow(AddCommentComponent, data, windowConfig).then((window) => {
      window.onDataChange.subscribe((res) => {
        this.getComments();
        this.comment = new Comment();
        this.selectedItems = [];
        window.close(true);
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
          document.getElementById('froala-editor').addEventListener('tribute-replaced', (e) => {
            console.log(e);
          });
          editor.events.on('keydown', (e) => {
            if (e.which == 13 && self.tribute.isActive) {
              return false;
            }
          });
        },
      },
    };
  }

  downloadFile(fileId, fileName) {
    this.uploadService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
    });
  }

  saveReaction(reaction: string) {
    this.commentReaction.user = UserManagement.toAIUser(this.currentUser);
    this.commentReaction.reaction = reaction.toUpperCase();
    if (this.reactionExists(this.selectedComment, reaction.toUpperCase())) {
      this.commentService.deleteReaction(this.commentReaction, this.selectedComment.id).subscribe((res) => {
        this.getComments();
      });
    } else {
      this.commentService.saveReaction(this.commentReaction, this.selectedComment.id).subscribe((res) => {
        this.getComments();
      });
    }
  }

  async saveComment() {
    this.comment.author = UserManagement.toAIUser(this.currentUser);
    this.comment.selectedMentionUser = this.selectedItems;
    this.comment.documents = this.documents.map((document) => new MessageDocument(document));
    this.comment.dateTimeCreation = new Date().getTime();
    const createComment = () => {
      return this.commentService.createComment(this.data.post.id, this.comment).toPromise();
    };
    const handleSuccessCommentAddition = (data) => {
      this.getComments();
      this.comment = new Comment();
      this.selectedItems = [];
      this.documents = [];
    };
    const data = await createComment();
    handleSuccessCommentAddition(data);
  }

  getSelectedComment(comment: any) {
    this.selectedComment = comment;
  }

  editComment(comment: Comment) {
    let data = {
      comment,
      post: this.post,
      isComment: false,
    };
    const windowConfig = this.windowConfigService.createConfig(ADD_ANSWER_CONFIG, 'Edit Comment');
    this.windowService
      .openWindowDeprecated(
        AddCommentComponent,
        data,
        windowConfig,
        this.windowConfigService.createConfig(null, 'Edit Comment'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.getComments();
          window.close(true);
        });
      });
  }

  deleteComment() {
    this.confirmationDialogService
      .displayConfirmModal(this.translationData.CONFIRMATION.DELETE_COMMENT, null)
      .subscribe(() => {
        if (this.selectedComment.id != null) {
          this.commentService.removeComment(this.selectedComment.id).subscribe((res) => {
            this.getComments();
          });
        }
        for (let comment of this.comments) {
          if (comment.id === this.selectedComment.id) {
            this.comments = this.comments.filter((f) => f.id !== this.selectedComment.id);
            break;
          }
        }
      });
  }

  deletePost() {
    this.confirmationDialogService
      .displayConfirmModal(this.translationData.CONFIRMATION.DELETE_POST, null)
      .subscribe(() => {
        if (this.post.id != null) {
          this.postService.removePost(this.post.id).subscribe((res) => {
            this.dataChangeEvent.emit();
          });
        }
      });
  }

  editPost() {
    let data = {
      ...this.data,
      editMode: true,
      category: this.data.category,
      post: this.post,
    };
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_MEDIA.editPost;
    this.windowService
      .openWindowDeprecated(AddPostComponent, data, this.windowConfigService.createConfig(windowConf, 'Edit Post'))
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.getPost();
        });
      });
  }

  displayTimeDifference(dateTimeCreation: any): string {
    const currentDate = new Date();
    const timeDifference = currentDate.getTime() - dateTimeCreation.getTime();
    const seconds = Math.floor(timeDifference / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);
    const days = Math.floor(hours / 24);
    const weeks = Math.floor(days / 7);
    const months = Math.floor(weeks / 30);
    const year = Math.floor(months / 12);
    if (seconds < 60) {
      return `${seconds} seconds ago`;
    } else if (minutes < 60) {
      return `${minutes} minutes ago`;
    } else if (hours < 24) {
      return `${hours} hours ago`;
    } else if (days < 7) {
      return `${days} days ago`;
    } else if (weeks < 4) {
      return `${weeks} weeks ago`;
    } else if (months < 12) {
      return `${months} months ago`;
    }
    return dateTimeCreation;
  }

  getPost() {
    this.postService.getPostById(this.post.id).subscribe((quest) => {
      this.post = quest;
      this.post.author.image.blobPath = this.currentUser.imageDto.blobPath;
      this.downloadAndSetBlobPath(this.post.document);
    });
  }

  getReactionClass(reaction: string): string {
    const reactionClassMap = {
      LIKE: 'fa fa-thumbs-up emoji-reaction-comment',
      HEART: 'fa fa-heart emoji-reaction-comment',
      CHECK: 'fa fa-check emoji-reaction-comment',
      SMILE: 'fa fa-smile-o emoji-reaction-comment',
      LAUGH: 'far fa-laugh emoji-reaction-comment',
      UNSATISFIED: 'fa fa-meh-o emoji-reaction-comment',
      DEFAULT: 'fa fa-frown-o emoji-reaction-comment',
    };

    return reactionClassMap[reaction] ?? reactionClassMap.DEFAULT;
  }

  getReactionReplyClass(reaction: string): string {
    const reactionClassMap = {
      LIKE: 'fa fa-thumbs-up emoji-reaction-reply',
      HEART: 'fa fa-heart emoji-reaction-reply',
      CHECK: 'fa fa-check emoji-reaction-reply',
      SMILE: 'fa fa-smile-o emoji-reaction-reply',
      LAUGH: 'far fa-laugh emoji-reaction-reply',
      UNSATISFIED: 'fa fa-meh-o emoji-reaction-reply',
      DEFAULT: 'fa fa-frown-o emoji-reaction-reply',
    };

    return reactionClassMap[reaction] ?? reactionClassMap.DEFAULT;
  }

  getReactionsByComment(comment: Comment): any[] {
    const reactions = [];
    const reactionMap = new Map<string, any[]>();

    comment.reactions.forEach((reaction) => {
      const { user, reaction: reactionType } = reaction;
      const users = this.toTitleCase(`${user.firstName} ${user.lastName}`);

      if (!reactionMap.has(reactionType)) {
        reactionMap.set(reactionType, []);
      }

      reactionMap.get(reactionType).push(users);
    });

    reactionMap.forEach((users, reactionType) => {
      if (users.length > 0) {
        reactions.push({
          reaction: reactionType,
          count: users.length,
          users: users.join(' \n '),
        });
      }
    });

    return reactions;
  }

  toTitleCase(str: string): string {
    return str
      .toLowerCase()
      .split(' ')
      .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
      .join(' ');
  }

  viewFile(id: number, name: string) {
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id, name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          'PREVIEW',
        ),
      )
      .then(() => {});
  }

  getPostDocument() {
    if (this.post.document != null) this.downloadAndSetBlobPath(this.post.document);
  }

  deleteFile(fileId: number) {
    this.documents.find((doc) => doc.id == fileId) ? this.deletedDocs.push(fileId) : noop();
    let index = this.documents.findIndex((d) => d.id == fileId);
    this.documents.splice(index, 1);
    this.onDocumentDelete.emit(this.deletedDocs);
  }

  private sortCommentsByCreationDate() {
    this.comments = this.comments.sort((a, b) => a.dateTimeCreation - b.dateTimeCreation);
  }

  private reactionExists(concernedComment: Comment, newReaction: string) {
    for (let reaction of concernedComment.reactions) {
      if (reaction.user.id == this.currentUser.id && reaction.reaction == newReaction) {
        return true;
      }
    }
    return false;
  }
}

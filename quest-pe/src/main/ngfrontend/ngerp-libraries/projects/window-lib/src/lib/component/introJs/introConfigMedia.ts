export const INTRO_CONFIG_MEDIA = {
  Chat: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Chat module in Quest</strong>.<br><br>' +
          'Here you can <strong>manage conversations and communicate</strong> with users.',
        position: 'top',
      },
      {
        element: '#chatSidebar',
        title: 'Chat Panel',
        intro: 'This panel contains your <strong>profile, search, and conversations</strong>.',
        position: 'right',
      },
      {
        element: '#chatUserSection',
        title: 'User Profile',
        intro: 'View your <strong>profile information</strong> here.',
        position: 'bottom',
      },
      {
        element: '#chatSearchBar',
        title: 'Search Conversations',
        intro: 'Search for a <strong>conversation by name</strong>.',
        position: 'bottom',
      },
      {
        element: '#chatNewConversation',
        title: 'New Conversation',
        intro: 'Click here to <strong>start a new conversation</strong>.',
        position: 'right',
      },

      {
        element: '#chatConversationList',
        title: 'Conversations',
        intro: 'Browse your <strong>conversations</strong> and see recent messages.',
        position: 'right',
      },
      {
        element: '#chatConversationItem',
        title: 'Open Conversation',
        intro: 'Select a conversation to <strong>open and view messages</strong>.',
        position: 'right',
      }, // new conversation
      {
        element: '#chatAddBox',
        title: 'New Conversation',
        intro: 'Create a <strong>conversation or group</strong>.<br><br>' + 'Add members and start communicating.',
        position: 'top',
      },
      {
        element: '#chatConversationForm',
        title: 'Conversation Details',
        intro: 'Define the <strong>group name</strong> if needed and prepare your conversation.',
        position: 'top',
      },
      {
        element: '#chatMembersSelection',
        title: 'Select Members',
        intro: 'Choose the <strong>members</strong> to include in the conversation.',
        position: 'top',
      },
      {
        element: '#chatConversationActions',
        title: 'Create Conversation',
        intro: 'Click <strong>Save</strong> to create the conversation.',
        position: 'top',
      },
      // chat
      {
        element: '#chatSection',
        title: 'Conversation',
        intro:
          'This is your <strong>main conversation area</strong>.<br><br>' +
          'All messages and interactions happen here.',
        position: 'top',
      },
      {
        element: '#chatHeader',
        title: 'Conversation Header',
        intro:
          'View <strong>conversation details</strong>.<br><br>' +
          'See participants and access <strong>additional options</strong>.',
        position: 'bottom',
      },
      {
        element: '#chatSearchSection',
        title: 'Search Messages',
        intro: 'Search within the conversation.<br><br>' + 'Navigate between <strong>matching results</strong>.',
        position: 'bottom',
      },
      {
        element: '#chatMessagesSection',
        title: 'Messages Area',
        intro: 'View all <strong>messages and interactions</strong>.<br><br>' + 'Includes text, files and reactions.',
        position: 'top',
      },
      {
        element: '#chatMessagesContainer',
        title: 'Conversation Flow',
        intro: 'Scroll through messages.<br><br>' + 'Messages are grouped by <strong>date and sender</strong>.',
        position: 'top',
      },
      {
        element: '#chatInputSection',
        title: 'Message Input',
        intro: 'Write and send messages.<br><br>' + 'You can also <strong>attach documents or media</strong>.',
        position: 'top',
      },
    ],
  },

  forum: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Forum</strong>.<br><br>' +
          'Here you can <strong>browse posts, share ideas, and interact with discussions</strong>.',
        position: 'top',
      },
      {
        element: '#forumSideMenu',
        title: 'Navigation',
        intro: 'Use this menu to <strong>navigate between sections</strong>.',
        position: 'right',
      },
      {
        element: '#forumPostSection',
        title: 'Posts Section',
        intro: 'This section displays all <strong>forum posts</strong>.',
        position: 'bottom',
      },
      {
        element: '#addForumPostBtn',
        title: 'Add Post',
        intro: 'Click here to <strong>create and share a new post</strong>.',
        position: 'left',
      },
      {
        element: '#forumPostsList',
        title: 'Posts List',
        intro: 'Browse all <strong>available posts</strong> here.',
        position: 'top',
      },
      {
        element: '#openPostDiscussion',
        title: 'Open Discussion',
        intro: 'Click a post to <strong>open and view its discussion</strong>.',
        position: 'bottom',
      },
      //comments
      {
        element: '#postContentSection',
        title: 'Post Content',
        intro: 'This section shows the <strong>full post details</strong> and related content.',
        position: 'bottom',
      },
      {
        element: '#followPostButton',
        title: 'Follow Post',
        intro:
          'Use the <strong>star icon</strong> to follow or unfollow the post.<br><br>' +
          'Access <strong>options</strong> to edit or delete the post.',
        position: 'left',
      },
      {
        element: '#commentFooter',
        title: 'Write Comment',
        intro: 'Write your <strong>comment</strong> here.',
        position: 'top',
      },
      {
        element: '#commentDocumentUpload',
        title: 'Upload Files',
        intro: 'Attach <strong>documents or media</strong> to your comment.',
        position: 'left',
      },
      {
        element: '#postCommentButton',
        title: 'Post Comment',
        intro: 'Click here to <strong>publish your comment</strong>.',
        position: 'left',
      },
    ],
  },
  addPost: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Add Post</strong>.<br>Create a discussion by entering a topic, writing your content, and optionally attaching documents.',
        position: 'top',
      },
      {
        element: '#addPostForm',
        title: 'Write Your Post',
        intro:
          'Provide a <strong>topic</strong>, write your <strong>content</strong>, and choose the visibility of the post.',
        position: 'top',
      },
      {
        element: '#postDocumentUpload',
        title: 'Attach Documents',
        intro: 'You can upload a <strong>document</strong> to provide additional information related to your post.',
        position: 'top',
      },
      {
        element: '#postFooter',
        title: 'Post Actions',
        intro: 'Use these buttons to <strong>save or cancel</strong> the post.',
        position: 'top',
      },
    ],
  },
  editPost: {
    steps: [
      {
        title: 'Welcome',
        intro:
          'Welcome to <strong>Edit Post</strong>.<br><br>' +
          'Update your <strong>topic, content, and settings</strong> to improve your discussion.',
        position: 'top',
      },
      {
        element: '#addPostForm',
        title: 'Edit Post',
        intro: 'Modify the <strong>topic, content, visibility, and tags</strong> of your post.',
        position: 'top',
      },
      {
        element: '#postDocumentUpload',
        title: 'Manage Documents',
        intro: 'Add or update a <strong>document</strong> related to your post.',
        position: 'top',
      },
      {
        element: '#postFooter',
        title: 'Save Changes',
        intro: 'Click <strong>Save</strong> to update the post or <strong>Cancel</strong> to discard changes.',
        position: 'top',
      },
    ],
  },
  messages: {
    steps: [],
  },
  sendmsgs: {
    steps: [],
  },

  newconversation: {
    steps: [],
  },
  sendEmail: {
    steps: [
      {
        title: 'Welcome to Send email',
        intro: 'Send an email to this contact.',
        position: 'top',
      },
      {
        element: '#emailSender',
        title: 'Sender',
        intro: 'This is your email address.',
        position: 'right',
      },
      {
        element: '#emailRecipients',
        title: 'Recipients',
        intro: 'Only declared contact emails are available <strong>(main and secondary)</strong>.',
        position: 'right',
      },
      {
        element: '#emailSubject',
        title: 'Subject',
        intro: 'Enter the email subject.',
        position: 'right',
      },
      {
        element: '#emailBody',
        title: 'Message',
        intro: 'Write your message here.',
        position: 'right',
      },
      {
        element: '#emailAttachments',
        title: 'Attachments',
        intro: 'Attach files if needed.',
        position: 'right',
      },
      {
        element: '#sendEmailButtonTrigger',
        title: 'Send',
        intro: 'Click here to send the email.',
        position: 'right',
      },
    ],
  },
};

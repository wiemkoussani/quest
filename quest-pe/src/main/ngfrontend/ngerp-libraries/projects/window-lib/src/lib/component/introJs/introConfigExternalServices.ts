export const INTRO_CONFIG_EXTERNAL_SERVICES = {
  generateExternalLink: {
    steps: [
      {
        title: 'Welcome to the Generate meeting link',
        intro: 'Here you can select an account to generate an online meeting link for this activity.',
        position: 'top',
      },
      {
        element: '#accountSelectWrapper',
        title: 'Select an account',
        intro:
          'This list contains your configured accounts. To add one, go to <strong>Administration &gt; Third-party APIs</strong>.',
        position: 'right',
      },
      {
        element: '#generateLinkButton',
        title: 'Generate',
        intro: 'Click here to generate the link and attach it to the activity.',
        position: 'bottom',
      },
    ],
  },

  googleDriveImport: {
    steps: [
      {
        title: 'Welcome to Google Drive Import',
        intro: 'Import files directly from your Google Drive.',
        position: 'top',
      },
      {
        element: '#accountSelectWrapper',
        title: 'Select Account',
        intro: 'Choose a Google Drive account. Configure in <strong>Administration &gt; Third-party APIs</strong>.',
        position: 'right',
      },

      {
        element: '#importDriveFileButton',
        title: 'Import',
        intro: 'Click to import selected files.',
        position: 'top',
      },
    ],
  },
};

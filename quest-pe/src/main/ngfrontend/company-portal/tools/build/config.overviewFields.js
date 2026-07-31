
const { resolve, relative } = require('path');
const { writeFileSync } = require('fs-extra');
const fs = require('fs');
const overviewConfig = require('config');

// Get all the config options
const configJSON = overviewConfig;
// Resolve the path for the file we are going to create
const file = resolve(__dirname, '..', '..', 'src', 'environments', 'overviewFieldsConfig.ts');

// Write our file with the config
writeFileSync(file,
    `// IMPORTANT: THIS FILE IS AUTO GENERATED! DO NOT MANUALLY EDIT OR CHECKIN!
/* tslint:disable */
export const CONFIG = ${JSON.stringify(configJSON['overviewConfig'], null, 4)};
/* tslint:enable */
`, { encoding: 'utf-8' });

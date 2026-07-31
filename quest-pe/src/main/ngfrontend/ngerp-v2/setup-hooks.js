const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const hookTemplate = fs.readFileSync('./pre-commit-template.sh', 'utf8');
const gitRoot = execSync('git rev-parse --show-toplevel', { encoding: 'utf8' }).trim();
const hookPath = path.join(gitRoot, '.git', 'hooks', 'pre-commit');

fs.writeFileSync(hookPath, hookTemplate);
fs.chmodSync(hookPath, 0o755);

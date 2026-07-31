const { resolve, relative } = require("path");
const { writeFileSync } = require("fs-extra");
const fs = require("fs");
const config = require("config");

// Get all the config options
const configJSON = config;

const srcLogoPath = resolve(__dirname, "..", configJSON["authLogoPath"]);
const targetLogoPath = resolve(
  __dirname,
  "..",
  "..",
  "projects",
  "login-app",
  "src",
  "assets",
  "img",
  "logo.auth.png"
);
fs.copyFile(srcLogoPath, targetLogoPath, (err) => {
  if (err) throw err;
  console.log("Logo was copied to destination folder: " + targetLogoPath);
});

// Notify us that it was successful
// console.log(`Wrote config to ${relative(resolve(__dirname, '..', '..'), file)}`);

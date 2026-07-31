const axios = require("axios");
const fs = require("fs");
const path = require("path");
const { apiUrlProdTest: apiUrl } = require('../../../ngerp-v2/tools/build/questConfigUrls');

const i18nFileName = "_static.json";
const i18nDirectory = "./src/assets/i18n";

loadCompanies().then((idArray) => {
    idArray.forEach((company) => {
        updateI18nFile(company);
    });
});

async function updateI18nFile(company) { // this function is responsible for updating backup-files(static files) in build time
    const i18nFilePath = path.join(i18nDirectory, company + i18nFileName);

    try {
        // Make sure the i18n directory exists, create it if not
        if (!fs.existsSync(i18nDirectory)) {
            fs.mkdirSync(i18nDirectory, { recursive: true });
        }

        // Check if the i18n file exists, create it if not
        if (!fs.existsSync(i18nFilePath)) {
            // Create an empty array
            fs.writeFileSync(i18nFilePath, "[]");
        }

        console.log("apiUrl file " + apiUrl + company);
        // Make an API call to fetch the updated translations
        const response = await axios.get(apiUrl + company);

        // Assuming the API response contains the updated translation object
        const updatedTranslationsObject = response.data;

        delete updatedTranslationsObject._id;
        delete updatedTranslationsObject._rev;

        // Convert the object's values into an array
        const updatedTranslationsArray = Object.values(updatedTranslationsObject);

        // Write the updated translations as an array to the i18n file
        fs.writeFileSync(
            i18nFilePath,
            JSON.stringify(updatedTranslationsArray, null, 2)
        );

        console.log("i18n file " + i18nFilePath + " updated successfully.");
    } catch (error) {
        console.error("Error updating i18n file " + i18nFilePath + ":", error);
    }
}

async function loadCompanies() {// this function is responsible for loading the data of all clients
    try {
        // Make an API call to get the data
        const response = await axios.get(apiUrl + "all");
        const responseData = response.data;
        // Check if the "rows" array exists in the response
        if (responseData && Array.isArray(responseData)) {
            // Extract the "id" values from the "rows" array
            const idArray = responseData.map((row) => row.id);
            return idArray;
        } else {
            console.error("Invalid or missing data structure in the API response.");
            return [];
        }
    } catch (error) {
        console.error("Error fetching company IDs:", error);
        return [];
    }
}

package com.africinvest.app;

import com.africinvest.erp.domain.gitCommits.BuildInfo;
import com.africinvest.erp.domain.gitCommits.GitCommitInfo;
import com.africinvest.erp.enumerations.GitCommitTypeEnum;
import com.africinvest.erp.repository.commits.BuilInfoRepository;
import com.africinvest.erp.repository.commits.GitCommitInfoRepository;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Component
@PropertySource(value = {"classpath:git.properties"})
public class GitCommitsHandler {

  private static final Logger LOGGER = Logger.getLogger(GitCommitsHandler.class.getName());
  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
  private final GitCommitInfoRepository commitInfoRepo;
  private final BuilInfoRepository builInfoRepository;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(
      System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  @Value("${git.tags}")
  private String TAGS;
  @Value("${git.closest.tag.commit.count}")
  private String CLOSEST_TAG_COMMIT_COUNT;
  @Value("${git.build.version}")
  private String BUILD_VERSION;
  @Value("${git.commit.user.name}")
  private String COMMIT_USER_NAME;
  @Value("${git.commit.id.abbrev}")
  private String COMMIT_ID_ABBREV;
  @Value("${git.branch}")
  private String BRANCH;
  @Value("${git.build.host}")
  private String BUILD_HOST;
  @Value("${git.commit.id.describe-short}")
  private String COMMIT_ID_DESCRIBE_SHOT;
  @Value("${git.commit.id.describe}")
  private String COMMIT_ID_DESCRIBE;
  @Value("${git.build.user.email}")
  private String BUILD_USER_EMAIL;
  @Value("${git.commit.id}")
  private String COMMIT_ID;
  @Value("${git.commit.message.short}")
  private String COMMIT_MESSAGE_SHORT;
  @Value("${git.commit.user.email}")
  private String COMMIT_USER_EMAIL;
  @Value("${git.closest.tag.name}")
  private String CLOSEST_TAG_NAME;
  @Value("${git.commit.time}")
  private String COMMIT_TIME;
  @Value("${git.build.time}")
  private String BUILD_TIME;
  @Value("${git.build.user.name}")
  private String BUILD_USER_NAME;
  @Value("${git.dirty}")
  private boolean IS_DIRTY;
  @Value("${git.commit.message.full}")
  private String COMMIT_MESSAGE_FULL;
  @Value("${git.remote.origin.url}")
  private String REMOTE_ORIGIN_URL;
  @Value("${spring.profiles.active}")
  private String activeProfile;


  public GitCommitsHandler(GitCommitInfoRepository commitInfoRepo,
      BuilInfoRepository builInfoRepository) {
    this.commitInfoRepo = commitInfoRepo;
    this.builInfoRepository = builInfoRepository;
  }

  // Converts Unicode punctuation to ASCII and strips the rest
  private static String sanitizeForDatabase(String text) {
    if (text == null) {
      return null;
    }
    String replaced = text
        .replace("→", "->")
        .replace("←", "<-")
        .replace("↔", "<->")
        .replace("–", "-")
        .replace("—", "--")
        .replace("‘", "'").replace("’", "'")
        .replace("“", "\"").replace("”", "\"")
        .replace("…", "...");
    String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFKD);
    return normalized.replaceAll("[^\\p{ASCII}]", "");
  }

  @PostConstruct
  void updateCommitInfos() {
    if (generateTableNamingFiles) {
      return;
    }
    try {
      BuildInfo build = getLogsAfterLastBuild();
      if (build != null) {
        List<GitCommitInfo> savedCommits = commitInfoRepo.saveAll(build.getCommits());
        build.setCommits(savedCommits);
        builInfoRepository.save(build);
      }
    } catch (Exception e) {
      LOGGER.log(Level.WARNING, "Unable to update git commit history, skipping", e);
    }
  }

  public BuildInfo getLogsAfterLastBuild() throws IOException {
    BuildInfo build = null;
    DateFormat df = new SimpleDateFormat(DateFormatConstants.ISO_TIMESTAMP);
    List<JsonNode> commits = getCommitsFromJsonFile();
    Optional<BuildInfo> lastBuild = builInfoRepository.findFirstByOrderByBuildTimeDesc();
    Date lastBuildDate = lastBuild.map(BuildInfo::getBuildTime).orElse(null);
    try {
      if (lastBuildDate == null || df.parse(BUILD_TIME).getTime() != lastBuildDate.getTime()) {
        build = createNewBuildInfo(df);
        GitCommitInfo lastCommit = commitInfoRepo.getLastCommit();
        List<JsonNode> delta = getDeltas(commits, lastCommit);
        addDeltaToBuild(build, delta);
      }
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
    return build;
  }

  private void addDeltaToBuild(BuildInfo build, List<JsonNode> delta) throws ParseException {
    for (JsonNode commitNode : delta) {
      String commitDateStr = commitNode.get("commit_date").asText();
      Date commitDate = parseDateString(commitDateStr);
      String subject = sanitizeForDatabase(commitNode.get("subject").asText());
      build.getCommits().add(new GitCommitInfo(
          sanitizeForDatabase(commitNode.get("author_name").asText()), // committer username
          commitNode.get("short_hash").asText(), // abbreviated commit hash
          commitNode.get("hash").asText(), // full commit hash
          subject, //commit short message
          commitNode.get("author_email").asText(), // author email
          commitDate, // commit date
          sanitizeForDatabase(commitNode.get("body").asText()), // commit full message
          REMOTE_ORIGIN_URL,
          subject,
          null,
          false,
          getGitCommitType(subject)
      ));
    }
  }

  private BuildInfo createNewBuildInfo(DateFormat df) throws ParseException {
    return new BuildInfo(TAGS, CLOSEST_TAG_COMMIT_COUNT, BUILD_VERSION, BRANCH,
        BUILD_HOST, BUILD_USER_EMAIL, CLOSEST_TAG_NAME,
        df.parse(BUILD_TIME), BUILD_USER_NAME, IS_DIRTY, null, null, false);
  }

  public List<JsonNode> getCommitsFromJsonFile() throws IOException {
    String jsonFilePath = "";
    ObjectMapper objectMapper = new ObjectMapper();

    String rawJson = "";

    if (activeProfile.equals("dev")) {
      final String PROJECT_DIRECTORY = System.getProperty("user.dir");
      jsonFilePath = PROJECT_DIRECTORY + "/src/main/resources/git_info.json";
      rawJson = Files.readString(Path.of(jsonFilePath));
    } else {
      String resourcePath = "git_info.json";
      try (InputStream inputStream = GitCommitsHandler.class.getClassLoader().getResourceAsStream(resourcePath)) {
        if (inputStream == null) {
          return Collections.emptyList();
        }
        rawJson = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
      }
    }
    String sanitized = rawJson
        .replace("\\", "\\\\")                // escape backslashes
        .replace("\"", "\\\"")                // escape quotes
        .replace("\r", "\\r")                 // escape carriage returns
        .replace("\n", "\\n")                 // escape newlines
        .replaceAll("\\p{Cntrl}", "");        // strip control chars
    sanitized = sanitized.replaceAll(",(\\s*[\\]}])", "$1"); // remove trailing commas
    return objectMapper.readValue(rawJson, new TypeReference<List<JsonNode>>() {
    });
  }

  private Date parseDateString(String date) throws ParseException {
    OffsetDateTime convertedDate = OffsetDateTime.parse(date, DATE_TIME_FORMATTER);
    return Date.from(convertedDate.toInstant());
  }

  private List<JsonNode> getDeltas(List<JsonNode> commits, GitCommitInfo lastCommit) throws ParseException {
    List<JsonNode> deltas = new ArrayList<>();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX");
    SimpleDateFormat dateFormatparse = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
    if (lastCommit == null) {
      deltas = commits;
    } else {
      Date lastCommitDate = dateFormatparse.parse(lastCommit.getCommitTime().toString());
      for (JsonNode commitNode : commits) {
        String commitDateStr = commitNode.get("commit_date").asText();
        Date gitLogDateObj = dateFormat.parse(commitDateStr);
        if (gitLogDateObj.compareTo(lastCommitDate) > 0) {
          deltas.add(commitNode);
        }
      }
    }
    return deltas;
  }

  private GitCommitTypeEnum getGitCommitType(String commitMessage) {
    String commitType = "";
    Pattern pattern = Pattern.compile(RegexConstants.METHOD_SIGNATURE);
    Matcher matcher = pattern.matcher(commitMessage);
    if (matcher.find()) {
      commitType = matcher.group(1);
      if (commitType.equalsIgnoreCase(GitCommitTypeEnum.FEAT.toString())) {
        return GitCommitTypeEnum.FEAT;
      } else if (commitType.toUpperCase().equalsIgnoreCase(GitCommitTypeEnum.FIX.toString())) {
        return GitCommitTypeEnum.FIX;
      } else {
        return GitCommitTypeEnum.OTHER;
      }
    } else {
      return null;
    }

  }
}

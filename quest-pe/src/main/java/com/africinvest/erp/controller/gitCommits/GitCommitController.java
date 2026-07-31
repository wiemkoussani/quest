package com.africinvest.erp.controller.gitCommits;

import com.africinvest.erp.dto.gitCommits.BuildInfoDto;
import com.africinvest.erp.dto.gitCommits.GitCommitInfoDto;
import com.africinvest.erp.service.gitCommits.BuildInfoService;
import com.africinvest.erp.service.gitCommits.GitCommitInfoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/release-notes")
public class GitCommitController {

  private final BuildInfoService buildInfoService;
  private final GitCommitInfoService gitCommitInfoService;


  @GetMapping("/build/deltas")
  public ResponseEntity<List<BuildInfoDto>> getDeltas() {
    return new ResponseEntity<>(buildInfoService.getBuildInfos(), HttpStatus.OK);
  }

  @GetMapping(value = "/build/tags")
  public ResponseEntity<List<String>> getTags() {
    return new ResponseEntity<>(buildInfoService.findTags(), HttpStatus.OK);
  }

  @PostMapping(value = "/build")
  public ResponseEntity<BuildInfoDto> save(@RequestBody BuildInfoDto buildInfoDto) {
    return new ResponseEntity<>(buildInfoService.save(buildInfoDto), HttpStatus.OK);
  }

  @PostMapping(value = "/commit")
  public ResponseEntity<GitCommitInfoDto> save(@RequestBody GitCommitInfoDto commitInfoDto) {
    return new ResponseEntity<>(gitCommitInfoService.save(commitInfoDto), HttpStatus.OK);
  }

  @PostMapping(value = "/build/merge/{id}")
  public ResponseEntity<Void> save(@PathVariable Long id) {
    buildInfoService.mergeBuildWithRecentOne(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}

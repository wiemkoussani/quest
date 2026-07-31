package com.africinvest.erp.dto.gitCommits;

import com.africinvest.erp.enumerations.GitCommitTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GitCommitInfoDto {

    private Long id;
    private String commitUsername;
    private String commitIdAbbrev;
    private String commitId;
    private String commitMessageShort;
    private String commitUserEmail;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date commitTime;

    private String commitMessageFull;
    private String remoteOriginUl;
    private String title;
    private String description;
    private boolean isVisibleForClient;

    private GitCommitTypeEnum type;
}

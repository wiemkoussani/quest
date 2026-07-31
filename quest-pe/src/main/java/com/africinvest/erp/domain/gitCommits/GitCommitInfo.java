package com.africinvest.erp.domain.gitCommits;

import com.africinvest.erp.enumerations.GitCommitTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class GitCommitInfo {

    @Id
    @GeneratedValue(generator = "increment")
    @GenericGenerator(name = "increment", strategy = "increment")
    private Long id;

    @Column
    private String commitUsername;
    @Column
    private String commitIdAbbrev;
    @Column
    private String commitId;
    @Column(length = 3000)
    private String commitMessageShort;
    @Column
    private String commitUserEmail;

    @Column
    private Date commitTime;
    @Column(columnDefinition = "TEXT")
    private String commitMessageFull;
    @Column
    private String remoteOriginURl;

    @Column(columnDefinition = "TEXT")
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private boolean isVisibleForClient;

    @Column
    private GitCommitTypeEnum type;

    public GitCommitInfo(String commitUsername, String commitIdAbbrev, String commitId, String commitMessageShort, String commitUserEmail,
                         Date commitTime, String commitMessageFull, String remoteOriginURl, String title,
                         String description, boolean isVisibleForClient, GitCommitTypeEnum type) {
        this.commitUsername = commitUsername;
        this.commitIdAbbrev = commitIdAbbrev;
        this.commitId = commitId;
        this.commitMessageShort = commitMessageShort;
        this.commitUserEmail = commitUserEmail;
        this.commitTime = commitTime;
        this.commitMessageFull = commitMessageFull;
        this.remoteOriginURl = remoteOriginURl;
        this.title = title;
        this.description = description;
        this.isVisibleForClient = isVisibleForClient;
        this.type = type;
    }
}


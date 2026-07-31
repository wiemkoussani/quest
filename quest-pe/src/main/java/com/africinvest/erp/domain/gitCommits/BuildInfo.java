package com.africinvest.erp.domain.gitCommits;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuildInfo {


    @OneToMany
    List<GitCommitInfo> commits = new ArrayList<>();
    @Id
    @GeneratedValue(generator = "increment")
    @GenericGenerator(name = "increment", strategy = "increment")
    private Long id;
    @Column
    private String tags;
    @Column
    private String closestTagCommitCount;
    @Column
    private String buildVersion;
    @Column
    private String branch;
    @Column
    private String buildHost;
    @Column
    private String buildUserEmail;
    @Column
    private String closestTagName;
    @Column
    private Date buildTime;
    @Column
    private String buildUsername;
    @Column
    private boolean isDirty;
    @Column(columnDefinition = "TEXT")
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private boolean isVisibleForClient;

    public BuildInfo(String tags, String closestTagCommitCount, String buildVersion, String branch,
                     String buildHost, String buildUserEmail, String closestTagName, Date buildTime,
                     String buildUsername, boolean isDirty, String title, String description,
                     boolean isVisibleForClient) {
        this.tags = tags;
        this.closestTagCommitCount = closestTagCommitCount;
        this.buildVersion = buildVersion;
        this.branch = branch;
        this.buildHost = buildHost;
        this.buildUserEmail = buildUserEmail;
        this.closestTagName = closestTagName;
        this.buildTime = buildTime;
        this.buildUsername = buildUsername;
        this.isDirty = isDirty;
        this.title = title;
        this.description = description;
        this.isVisibleForClient = isVisibleForClient;
    }
}

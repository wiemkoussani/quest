package com.africinvest.erp.dto.gitCommits;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class Delta {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date buildTime;
    private List<GitCommitInfoDto> commits;

    public Delta(Date buildTime) {
        this.buildTime = buildTime;
        this.commits = new ArrayList<>();
    }

    public Delta() {
        this.commits = new ArrayList<>();
    }
}
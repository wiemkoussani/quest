package com.africinvest.erp.dto.document;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class DocumentLiteDto {
    private String description;

    private String summary ;

    private Long id;

    private String name;

    private boolean exclusive;

    private Date docDate;

    private Integer year;

    private Long dealId;

    private MultipartFile file;

    private Long notifyMe;

    private Date expireDate;

    private Long years;

    private Long months;

    private Long weeks;

    private Long days;

    private String documentName;

    private Date nextSent;

    private Date LastSent;

    private Date uploadDate;

    private String path;

    private GrantStatusEnum ftiGrantStatus;

    private DocumentSourceDto documentSource;
}

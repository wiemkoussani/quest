package com.africinvest.erp.dto.forum;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ReactionsEnum;
import lombok.Data;

import java.util.Date;

@Data
public class CommentReactionDto {
    private AIUserDto user;

    private ReactionsEnum reaction;

    private Date reactionDate;


}

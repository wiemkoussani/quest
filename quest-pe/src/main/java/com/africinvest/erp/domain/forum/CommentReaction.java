package com.africinvest.erp.domain.forum;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ReactionsEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class CommentReaction {
    @ManyToOne
    private AIUser user;

    private ReactionsEnum reaction;

    private Date reactionDate;
}

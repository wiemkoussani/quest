package com.africinvest.erp.dto.chat;

import com.africinvest.erp.service.chat.IMember;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class MemberDto implements Serializable {
    private Long id;

    private IMember member;

    private String type;

    private String name;

    public MemberDto(IMember member) {
        this.member = member;
    }

    public MemberDto() {}
}

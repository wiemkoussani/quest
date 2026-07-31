package com.africinvest.erp.domain.ai.chatbot.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttachedFile {

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;
}

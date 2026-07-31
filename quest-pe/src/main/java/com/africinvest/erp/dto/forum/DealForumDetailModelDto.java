package com.africinvest.erp.dto.forum;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class DealForumDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<PostDto> posts;
}

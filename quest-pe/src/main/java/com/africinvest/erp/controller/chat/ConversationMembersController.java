package com.africinvest.erp.controller.chat;

import com.africinvest.erp.dto.chat.ConversationDto;
import com.africinvest.erp.dto.chat.MemberDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.MemberNotFoundException;
import com.africinvest.erp.exception.OperationNotAuthorizedException;
import com.africinvest.erp.service.chat.IConversationMembersService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/conversations/members")
public class ConversationMembersController {
    final IConversationMembersService conversationMembersService;

    @GetMapping(value = "/investor/login")
    public ResponseEntity<MemberDto> getMemberByInvestorLogin(Principal principal) {
        ResponseEntity<MemberDto> responseEntity = null;
        try {
            if (principal != null) {
                responseEntity = new ResponseEntity<>(
                        conversationMembersService.getMemberByLogin(principal, QuestAppTypeEnum.INVESTOR),
                        HttpStatus.OK);
            }
        } catch (MemberNotFoundException e) {

            responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return responseEntity;

    }


    @GetMapping(value = "/login")
    public ResponseEntity<MemberDto> getMemberByLogin(Principal principal) {
        ResponseEntity<MemberDto> responseEntity = null;
        try {
            if (principal != null) {
                responseEntity = new ResponseEntity<>(
                        conversationMembersService.getMemberByLogin(principal,QuestAppTypeEnum.ERP),
                        HttpStatus.OK);
            }
        } catch (MemberNotFoundException e) {

            responseEntity = new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return responseEntity;

    }

    @GetMapping(value = "/search")
    public ResponseEntity<List<MemberDto>> getSearchedMembers(@RequestParam(name = "word") String word) {

        return new ResponseEntity<>(
                conversationMembersService.getSearchedMembers(word),
                HttpStatus.OK);

    }

    @GetMapping(value = "/{conversationId}/{currentMemberId}")
    public Set<MemberDto> getConversationMembers(
            @PathVariable Long conversationId,
            @PathVariable Long currentMemberId,
            Principal principal) throws OperationNotAuthorizedException {
        return conversationMembersService.getConversationMembers(conversationId, currentMemberId, principal);
    }

    @PostMapping(value = "/{conversationId}/{currentMemberId}")
    public ConversationDto addMember(@PathVariable Long currentMemberId,
                                     @PathVariable Long conversationId, @RequestBody List<Long> addedMembersIds,
                                     Principal principal)
            throws OperationNotAuthorizedException {
        return conversationMembersService.addMember(conversationId, addedMembersIds, currentMemberId, principal);
    }

    @PostMapping(value = "/group/{conversationId}/{currentMemberId}")
    public ConversationDto deleteMultipleMembersFromGroupConversation(
            @RequestBody List<Long> membersIds,
            @PathVariable Long conversationId,
            @PathVariable Long currentMemberId,
            Principal principal) throws OperationNotAuthorizedException {
        return conversationMembersService.deleteMembersFromGroupConversation(conversationId, membersIds, currentMemberId,
                principal);
    }

    @GetMapping(value = "/{conversationId}")
    public ResultListWrapper<MemberDto> getFilteredMembers(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @PathVariable Long conversationId) {
        PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
        return conversationMembersService.getFilteredMembers(pageRequest, searchTerm, conversationId);
    }

    @GetMapping(value = "/asGroups/{memberId}")
    public ResultListWrapper<ConversationDto> getGroupsAsMembers(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @PathVariable Long memberId) {
        PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
        return conversationMembersService.getGroupsAsMembers(pageRequest, searchTerm, memberId);
    }

    @PostMapping(value = "/mute-conversation/{conversationId}/{currentMemberId}")
    public void muteConversation(@PathVariable Long currentMemberId,
                                 @PathVariable Long conversationId,
                                 @RequestParam boolean mute,
                                 @RequestParam float muteDelay,
                                 Principal principal)
            throws OperationNotAuthorizedException {
        conversationMembersService.muteConversation(conversationId, currentMemberId, mute, muteDelay, principal);
    }

    @PostMapping(value = "/unmute-conversation/{conversationId}/{currentMemberId}")
    public void unmuteConversation(@PathVariable Long currentMemberId,
                                   @PathVariable Long conversationId) {
        conversationMembersService.unmuteConversation(conversationId, currentMemberId);
    }

    @GetMapping(value = "/page")
    public ResponseEntity<ResultListWrapper<MemberDto>> loadMemberPage(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @RequestParam(name = "memberId") Long memberId,
            Principal principal) throws OperationNotAuthorizedException {
        PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
        return new ResponseEntity<>(
                conversationMembersService.getMembersPage(pageRequest, searchTerm, memberId, principal), HttpStatus.OK);
    }
}

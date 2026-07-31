package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.CheckListMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.CheckList;
import com.africinvest.erp.dto.checklist.CheckListDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.workflow.CheckListRepository;
import com.africinvest.erp.service.Deal.IDealCheckListsService;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealCheckListsServiceImpl implements IDealCheckListsService {

  private final CheckListMapper checkListMapper;
  private final CheckListRepository checkListRepository;
//  @Override
//  @Transactional
//  public List<CheckListDto> getDealCheckLists(Long dealId) {
//    List<CheckList> CheckLists = checkListRepository.findByDealId(dealId);
//    List<CheckListDto> result = new ArrayList<>();
//    for (CheckList checkList : CheckLists) {
//      result.add(checkListMapper.checkListToCheckListDto(checkList));
//    }
//    return result;
//  }
@Override
@Transactional
public List<CheckListDto> getDealCheckLists(Long dealId) {
  List<CheckList> checkLists = checkListRepository.findByDealId(dealId);
  List<CheckListDto> result = new ArrayList<>();
  for (CheckList checkList : checkLists) {
    result.add(checkListMapper.checkListToCheckListDto(checkList));
  }
  return result;
}
}

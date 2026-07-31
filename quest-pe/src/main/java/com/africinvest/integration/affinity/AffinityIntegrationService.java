package com.africinvest.integration.affinity;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.CompanyExtraDetails;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.constants.RegexConstants;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.Principal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.transaction.Transactional;
import net.minidev.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@EnableScheduling
public class AffinityIntegrationService implements IAffinityIntegrationService {

  public static final int SALES_MULTIPLIER = 1000;
  public static final int IDENTIFICATION_YEAR_OFFSET = 1900;
  public static final int DIVISOR_FOR_EMPLOYEE_COUNT = 2;
  public static final int PARTS_SUBSTRING_OFFSET = 12;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  @Autowired
  AffinityTaskRepository affinityTaskRepository;
  @Autowired
  DealRepository dealRepository;
  @Autowired
  FundRepository fundRepository;
  @Autowired
  CompanyRepository companyRepository;
  @Autowired
  ParameterRepository parameterRepository;
  @Autowired
  AIUserRepository aiUserRepository;
  @Autowired
  InvestorRepository investorRepository;
  @Autowired
  ConflictingFieldsRepository conflictingFieldsRepository;
  @Autowired
  AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  @Autowired
  FicheESGRepository ficheESGRepository;
  @Autowired
  CountryRepository countryRepository;
  @Autowired
  LocationRepository locationRepository;
  @Autowired
  DealLifeCycleRepository dealLifeCycleRepository;
  @Autowired
  ImportActionsTaskRepository importActionsTaskRepository;
  @Autowired
  StatusRepository statusRepository;
  @Autowired
  AffinityUserRepository affinityUserRepository;
  Map<String, ActionTypeEnum> actionTypeMap = new HashMap<String, ActionTypeEnum>();
  Map<String, Method> taskBodyMethodMap = new HashMap<String, Method>();
  Map<String, String> conflictingFieldsMap = new HashMap<String, String>();
  Map<String, String> statusMap = new HashMap<String, String>();
  private RestTemplate restTemplate;
  @Value("${affinity.webhookApplicationUrl}")
  private String webhookApplicationUrl;
  @Autowired
  private ITransitionWorkflowService transitionWorkflowService;
  @Lazy
  @Autowired
  private WorkflowDefinitionMapper workflowDefinitionMapper;
  @Autowired
  private TeamMemberInstanceRepository teamMemberInstanceRepository;
  @Autowired
  private WorkflowInstanceRepository workflowInstanceRepository;
  @Autowired
  private DynamicDealTeamRepository dynamicDealTeamRepository;
  @Autowired
  private InvestmentEntityRepository investmentEntityRepository;
  @Autowired
  private IDealLifeCycleMailSenderFacadeService iMailSender;
  @Autowired
  private IWorkflowService workflowService;
  @Autowired
  private DynamicLifeCycleRepository dynamicLifeCycleRepository;
  @Autowired
  private IDealService dealService;
  @Autowired
  private DynamicStatusModificationRequestRepository requestRepository;
  @Autowired
  private IDynamicDealLifeCycleAffinityService dynamicDealLifeCycleAffinityService;
  @Autowired
  private AIUserRepository aiuserRepository;
  @Autowired
  private NotificationRepository notificationRepository;
  @Autowired
  private InvestmentTypeParameterRepository investmentTypeParameterRepository;
  @Autowired
  private AIUserMapper aiUserMapper;
  @Autowired
  private CompanyMapper companyMapper;

  private static final int FIRST_NAME_INDEX = 0;
  private static final int LAST_NAME_INDEX = 1;
  private static final int EMAIL_INDEX = 2;

  public AffinityIntegrationService() throws NoSuchMethodException {
    RestTemplate restTemplate = new RestTemplate();
    initializeActionTypeMap();
    initializeConflictingFieldsMap();
    // initializeInvestmentStage();
    initializeStatusMap();
    // initializeSectorMap();
    /** reflection api for task body **/
    taskBodyMethodMap.put("CompanyName", TaskBody.class.getMethod("setCompanyName", String.class));
    taskBodyMethodMap.put("Domain", TaskBody.class.getMethod("setDomain", String.class));
    taskBodyMethodMap.put("FieldName", TaskBody.class.getMethod("setFieldName", String.class));
    taskBodyMethodMap.put("FieldValue", TaskBody.class.getMethod("setFieldValue", String.class));
    taskBodyMethodMap.put("FundId", TaskBody.class.getMethod("setFundId", String.class));
    taskBodyMethodMap.put("FundName", TaskBody.class.getMethod("setFundName", String.class));
    taskBodyMethodMap.put("NewName", TaskBody.class.getMethod("setNewName", String.class));
    taskBodyMethodMap.put("TargetEntity",
        TaskBody.class.getMethod("setTargetEntity", String.class));
  }

  public String convertParameterValue(String affinityValue) {
    return "VC: " + affinityValue;
  }

  public void initializeStatusMap() {
    statusMap.put("JUST LANDED", "Identified");
    statusMap.put("WAITING FOR INFORMATION", "Identified");
    statusMap.put("PRELIMINARY DISCUSSION", "Identified");
    statusMap.put("PRE-SCREENING", "Screening Committee");
    statusMap.put("SCREENING", "Screening Committee");
    statusMap.put("TERM SHEET", "Term Sheet");
    statusMap.put("DUE DILIGENCE", "Due Diligence");
    statusMap.put("LEGAL", "Signing");
    statusMap.put("CLOSED", "In Portfolio");
    statusMap.put("ON HOLD", "On Hold");
    statusMap.put("TO BE KILLED (TO BE ANNOUNCED)", "On Hold");
    statusMap.put("TO BE KILLED (WAITING FOR INFO)", "On Hold");
    statusMap.put("KILLED", "Dead");
  }

  public void initializeActionTypeMap() {
    actionTypeMap.put("DEAL_CREATION", ActionTypeEnum.DEAL_CREATION);
    actionTypeMap.put("FIELD_VALUE_MODIFICATION", ActionTypeEnum.FIELD_VALUE_MODIFICATION);
    actionTypeMap.put("FIELD_VALUE_DELETED", ActionTypeEnum.FIELD_VALUE_DELETED);
    actionTypeMap.put("COMPANY_MODIFICATION", ActionTypeEnum.COMPANY_MODIFICATION);
    actionTypeMap.put("DEAL_DELETED", ActionTypeEnum.DEAL_DELETED);
  }

  public void initializeConflictingFieldsMap() {
    conflictingFieldsMap.put("Description (PitchBook)", "Description");
    conflictingFieldsMap.put("Description (Crunchbase)", "Description");
    conflictingFieldsMap.put("Investment Stage (PitchBook)", "InvestmentStage");
    conflictingFieldsMap.put("Investment Stage (Crunchbase)", "InvestmentStage");
    conflictingFieldsMap.put("Number of Employees (Crunchbase)", "NumberOfEmployees");
    conflictingFieldsMap.put("Number of Employees (PitchBook)", "NumberOfEmployees");
    conflictingFieldsMap.put("Location (Crunchbase)", "Location");
    conflictingFieldsMap.put("Location (PitchBook)", "Location");
  }

  public void convertAndSaveCompanyFields(String fieldName, String fieldValue, Company cmp,
      AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    if (conflictingFieldsMap.containsKey(fieldName)) {
      resolveAndSaveConflictingFields(fieldName, fieldValue, task);
    }
    if (fieldName.equals("Short Description")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        companyRepository.updateBusinessDescription(cmp.getId(), fieldValue);
      } else {
        // check description pitchbook && crunchbase
        ConflictingFields rst = conflictingFieldsRepository
            .findByTargetEntityIdAndFieldName(task.getTargetEntityId(), "Description");
        if (rst != null) {
          if (rst.getCrunchBaseValue() != null) {
            if (rst.getPitchbookValue() != null) {
              if (rst.getPitchbookValue().length() < rst.getCrunchBaseValue().length()) {
                companyRepository.updateBusinessDescription(cmp.getId(), rst.getCrunchBaseValue());
              } else {
                companyRepository.updateBusinessDescription(cmp.getId(), rst.getPitchbookValue());
              }
            }
          } else {
            companyRepository.updateBusinessDescription(cmp.getId(), rst.getPitchbookValue());
          }
        } else {
          companyRepository.updateBusinessDescription(cmp.getId(), null);
        }

        // companyRepository.updateBusinessDescription(cmp.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Sector")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        List<Parameter> africinvestSectors = parameterRepository.findParameterByValueAndType(
            convertParameterValue(fieldValue), ParameterTypeEnum.AFRICINVEST_SECTOR);
        if (africinvestSectors.isEmpty()) {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure("Parameter not found(Africinvest Sector): " + fieldValue);
        } else {
          companyRepository.updateAfricinvestSector(cmp.getId(), africinvestSectors.get(0));
          task.setState(TaskStateEnum.SUCCESS);
        }
      } else {
        companyRepository.updateAfricinvestSector(cmp.getId(), null);
        task.setState(TaskStateEnum.SUCCESS);
      }
    }
    if (fieldName.equals("Female-led")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        Boolean value = fieldValue.equals(("Yes")) ? true : false;
        companyRepository.updateFemaleLed(cmp.getId(), value);
      } else {
        companyRepository.updateFemaleLed(cmp.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Youth-led")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        Boolean value = fieldValue.equals(("Yes")) ? true : false;
        companyRepository.updateYouthLed(cmp.getId(), value);
      } else {
        companyRepository.updateYouthLed(cmp.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Business Model Type")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        List<Parameter> rst = parameterRepository.findParameterByValueAndType(fieldValue,
            ParameterTypeEnum.BUSINESS_MODEL_TYPE);
        if (rst.isEmpty()) {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure("Parameter not found(Business Model Type): " + fieldValue);
        } else {
          // cmp.setBusinessModelType(rst.get(0));
          companyRepository.updateBusinessModelType(cmp.getId(), rst.get(0));
          task.setState(TaskStateEnum.SUCCESS);
        }
      } else {
        companyRepository.updateBusinessModelType(cmp.getId(), null);
        task.setState(TaskStateEnum.SUCCESS);
      }
    }
    if (fieldName.equals("Year Founded (Crunchbase)")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        String year = fieldValue.split(RegexConstants.DOT_SPLIT)[0];
        companyRepository.updateYearOfStartActivity(cmp.getId(), Integer.valueOf(year));
      } else {
        companyRepository.updateYearOfStartActivity(cmp.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }

    AffinityTask savedTask = affinityTaskRepository.save(task);
    checkAndCreateNotification(savedTask);
  }

  void checkAndCreateNotification(AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    if (task.getState() == TaskStateEnum.FAILURE) {
      for (AffinityUser affinityUser : affinityUserRepository.findAll()) {
        Notification notification = new Notification();
        notification.setUser(affinityUser.getUser());
        notification.setRelatedEntityId(task.getId());
        notification.setDate(new Date());
        notification.setStatus(NotificationStatusEnum.ERROR);
        notification.setType(NotificationTypeEnum.AFFINITY);
        String fieldName = "";
        String relatedTo = "";
        if (task.getBody() != null) {
          //System.out.println("check notification =>" + task.getBody());
          TaskBody body = toTaskBody(task.getBody());
          if (body.getFieldName() != null) {
            fieldName = body.getFieldName();
          } else {
            fieldName = task.getActionType().toString();
          }
          if (body.getTargetEntity() == null) {
            relatedTo = body.getCompanyName() + "_" + body.getFundName();
          } else {
            if (body.getTargetEntity().equals("Company")) {
              relatedTo = body.getCompanyName();
            }
            if (body.getTargetEntity().equals("Deal")) {
              relatedTo = body.getCompanyName() + "_" + body.getFundName();
            }
          }

        }

        notification.setTitle("Affinity Task(" + relatedTo + "/" + fieldName + ")");
        notification.setDescription(task.getReasonOfFailure());
        notificationRepository.save(notification);
      }
    }

  }

  public void convertAndSaveDealFields(String fieldName, String fieldValue, Deal deal,
      AffinityTask task)
      throws UserNotFoundException, DealNotFoundException, DealLifeCycleNotFoundException,
      InvocationTargetException, IllegalAccessException {
    //System.out.println("### field name(related to deal)==>" + fieldName);
    //System.out.println("## convertAndSaveDealFields : fielName=>" + fieldName);
    if (conflictingFieldsMap.containsKey(fieldName)) {
      resolveAndSaveConflictingFields(fieldName, fieldValue, task);
    }
    if (fieldName.equals("KPIs")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        dealRepository.updateKpis(deal.getId(), fieldValue);
      } else {
        dealRepository.updateKpis(deal.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Source of Introduction")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        fieldValue = fieldValue.substring(1, fieldValue.length() - 1);
        List<String> values = Arrays.asList(fieldValue.split(","));
        String firstName = (values.get(0)).split(":")[1];
        String lastName = (values.get(1)).split(":")[1];
        String value = firstName + " " + lastName;
        dealRepository.updateSourceName(deal.getId(), value);
      } else {
        dealRepository.updateSourceName(deal.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);

    }
    if (fieldName.equals("Owners")) {
      fieldValue = fieldValue.substring(1, fieldValue.length() - 1);
      List<String> values = Arrays.asList(fieldValue.split(","));
      String firstName = (values.get(FIRST_NAME_INDEX)).split(RegexConstants.KEY_VALUE_DELIMITER)[1];
      String lastName = (values.get(LAST_NAME_INDEX)).split(RegexConstants.KEY_VALUE_DELIMITER)[1];
      String email = (values.get(EMAIL_INDEX)).split(RegexConstants.KEY_VALUE_DELIMITER)[1];
      List<AIUser> owners = aiUserRepository.findByLastNameAndFirstName(lastName, firstName);
      if (owners.size() == 1) {
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
          updateDeal(deal.getId(), owners.get(0));
          dealRepository.save(deal);
          task.setState(TaskStateEnum.SUCCESS);
        } else {
          updateDeal(deal.getId(), null);
          task.setState(TaskStateEnum.SUCCESS);
        }

      } else if (owners.size() > 1) {
        if (email != null) {
          List<AIUser> ownersWithEmail = aiUserRepository.findByLastNameAndFirstNameAndEmail(
              lastName,
              firstName, email);
          if (ownersWithEmail.size() > 1) {
            task.setState(TaskStateEnum.FAILURE);
            task.setReasonOfFailure("Duplicated User: " + firstName + " " + lastName);
          } else {
            // deal.setDealOwner(ownersWithEmail.get(0));
            if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
              updateDeal(deal.getId(), ownersWithEmail.get(0));
              task.setState(TaskStateEnum.SUCCESS);
            } else {
              updateDeal(deal.getId(), null);
              task.setState(TaskStateEnum.SUCCESS);
            }
          }
        } else {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure("Duplicated User: " + firstName + " " + lastName);
        }
      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("User not found: " + firstName + " " + lastName);
      }
    }
    if (fieldName.equals("Status")) {
      //System.out.println("****** status*****");
      String requestedStatusLabel = statusMap.get(fieldValue.toUpperCase());
      //System.out.println("****** requestedStatusLabel*****" + requestedStatusLabel);
      if (requestedStatusLabel != null) {
        if (requestedStatusLabel
            .equals(
                deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel())) {
          task.setState(TaskStateEnum.SUCCESS);
        } else {
          Status requestedStatus = statusRepository.findByLabel(requestedStatusLabel);
          if (requestedStatus != null) {
            if (requestRepository
                .findByDeal_IdAndRequestedStatusAndValidatedIsNull(deal.getId(), requestedStatus)
                .size() == 0) {
              SMRResponseDto response = dynamicDealLifeCycleAffinityService
                  .submitDynamicStatusModificationRequestAffinity(deal.getId(),
                      requestedStatus.getId(), null);

              if (response.getResponse().equals(SMRResponseEnum.RequestSent)
                  || response.getResponse().equals(SMRResponseEnum.RequestSentAndAutoValidated)) {
                task.setState(TaskStateEnum.SUCCESS);
              } else {
                String resp = response.getResponse().toString() + ":";
                task.setState(TaskStateEnum.FAILURE);
                if (response.getMissingMandatoryFields() != null) {
                  for (MandatoryFieldsEnum mandatoryField : response.getMissingMandatoryFields()) {
                    resp += " " + mandatoryField.toString() + ",";
                  }
                }
                if (response.getMissingTeamMembers() != null) {
                  for (TeamMemberDto teamMember : response.getMissingTeamMembers()) {
                    resp += " " + teamMember.getLabel() + ",";
                  }
                }
                if (response.getResponse().equals(SMRResponseEnum.NotPermittedTransition)) {
                  resp += "From " + deal.getDynamicLifeCycle().getWorkflowInstance()
                      .getCurrentStatus().getLabel() + " To " + requestedStatusLabel;
                  resp += "\n (Maybe there are tasks that have not yet been validated)";
                }
                //System.out.println("reasonOfFailure =====>" + resp);
                task.setState(TaskStateEnum.FAILURE);
                task.setReasonOfFailure(resp);
              }
            } else {
              task.setState(TaskStateEnum.FAILURE);
              task.setReasonOfFailure(" Not permitted transition : From "
                  + deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel()
                  + " To " + requestedStatusLabel);
            }

          } else {
            task.setState(TaskStateEnum.FAILURE);
            task.setReasonOfFailure("Requested Status not found: " + requestedStatusLabel);
          }
        }

      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Equivalent status not found: " + fieldValue);
      }

    }
    if (fieldName.equals("Investment Size")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        dealRepository.updateInvestmentSize(deal.getId(), Double.valueOf(fieldValue));
        task.setState(TaskStateEnum.SUCCESS);
      } else {
        // can not delete investmentSize
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Mandatory field");

      }
    }
    if (fieldName.equals("Total Round")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        dealRepository.updateTotalTransaction(deal.getId(), Double.valueOf(fieldValue));
      } else {
        dealRepository.updateTotalTransaction(deal.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Interested LPs")) {
      List<Investor> investors = investorRepository.findByShortName(fieldValue);
      if (!investors.isEmpty()) {
        if (dealRepository.countDealsInterestedLps(deal.getId(), investors.get(0).getId()) == 0) {
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
            dealRepository.updateInterestedLps(deal.getId(), investors.get(0));
            task.setState(TaskStateEnum.SUCCESS);
          } else {
            task.setState(TaskStateEnum.FAILURE);
            task.setReasonOfFailure("Interested LPs does not exist: " + fieldValue);
          }
        } else {
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
            dealRepository.deleteInterestedLps(deal.getId(), investors.get(0));
            task.setState(TaskStateEnum.SUCCESS);
          } else {
            task.setState(TaskStateEnum.FAILURE);
            task.setReasonOfFailure("Interested LPs already exist: " + fieldValue);
          }
        }

      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Investor not found: " + fieldValue);
      }

    }
    if (fieldName.equals("Revenues (000s, yearly, EUR)")) {
      if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_MODIFICATION) {
        dealRepository.updateSales(deal.getId(), Double.valueOf(fieldValue) * SALES_MULTIPLIER);
      } else {
        dealRepository.updateSales(deal.getId(), null);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    AffinityTask savedTask = affinityTaskRepository.save(task);
    checkAndCreateNotification(savedTask);
  }

  @Override
  @Transactional
  // @Scheduled(fixedDelay = 1000)
  public void getTasks()
      throws NoSuchMethodException, IllegalAccessException, InvocationTargetException,
      WorkflowDefinitionIsNotComplete, UserNotFoundException, DealNotFoundException,
      DealLifeCycleNotFoundException {
    //System.out.println("get tasks");
    RestTemplate restTemplate = new RestTemplate();
    Long affinityTaskId = importActionsTaskRepository.getMaxLastReceivedId() != null
        ? importActionsTaskRepository.getMaxLastReceivedId()
        : 0;
    //System.out.println(affinityTaskId);
    String url = webhookApplicationUrl + affinityTaskId;
    ResponseEntity<JSONObject[]> responseEntity = restTemplate.getForEntity(url,
        JSONObject[].class);
    List<JSONObject> receivedTasks = Arrays.asList(responseEntity.getBody());
    //System.out.println("received tasks==>" + receivedTasks);
    List<AffinityTask> tasks = new ArrayList<AffinityTask>();
    Long lastAffinityTaskId = affinityTaskId;
    for (JSONObject task : receivedTasks) {
      tasks.add(toAffinityTask(task));
      lastAffinityTaskId = Long.valueOf((Integer) task.get("id"));
    }
    List<AffinityTask> savedTasks = (List<AffinityTask>) affinityTaskRepository.saveAll(tasks);
    if (affinityTaskId < lastAffinityTaskId) {
      ImportActionsTask impActionTask = new ImportActionsTask(new Date(), lastAffinityTaskId);
      //System.out.println("****lastAffinityTaskId " + lastAffinityTaskId);
      importActionsTaskRepository.save(impActionTask);
    }

    for (AffinityTask task : savedTasks) {
      TaskBody body = toTaskBody(task.getBody());
      /*
       * //System.out.println(("** body.getCompanyName()===>" + body.getCompanyName()));
       * //System.out.println(("** task.geActionType()===>" + task.getActionType()));
       */
      if (task.getActionType() == ActionTypeEnum.DEAL_CREATION) {
        this.createNewDeal(body, task.getDate(), task);
      } else if (task.getActionType() == ActionTypeEnum.DEAL_DELETED) {
        this.deleteDeal(body, task.getDate(), task);
      } else if (body.getCompanyName() != null) {
        Company company = getCompanyByName(body.getCompanyName(), task);
        if (company != null) {
          // //System.out.println("company id=>" + company.getId());
          Deal deal;
          if (body.getTargetEntity().equals("Deal")) {
            if (body.getFundName() != null) {
              Fund fund = getFundByShortName(body.getFundName(), task);
              if (fund != null) {
                deal = dealRepository.findDealByFundIdAndCompanyId(fund.getId(), company.getId());
                /*
                 * //System.out.println("fetched deal===>" + deal.getId());
                 * //System.out.println("fetched deal date ==>" + deal.getCreationDate());
                 */
                task.setTargetEntityId(deal.getId());
                convertAndSaveDealFields(body.getFieldName(), body.fieldValue, deal, task);
              } else {
                task.setState(TaskStateEnum.FAILURE);
                task.setReasonOfFailure("Fund not : " + body.getFundName());
                affinityTaskRepository.save(task);
              }
            } else {
              // fetch all deals
              List<Deal> deals = dealRepository.findByCompanyId(company.getId());
              for (Deal d : deals) {
                task.setTargetEntityId(d.getId());
                convertAndSaveDealFields(body.getFieldName(), body.fieldValue, d, task);
              }
            }

          } else {// targetentity = company
            //System.out.println("------target Entity : Company -------");
            if (task.getActionType() == ActionTypeEnum.COMPANY_MODIFICATION) {
              companyRepository.updateName(company.getId(), body.getNewName());
              if (body.getDomain() != null) {
                companyRepository.updateWebsite(company.getId(), body.getDomain());
              }
              task.setState(TaskStateEnum.SUCCESS);
            } else {
              //System.out.println("field name==>" + body.getFieldName());
              task.setTargetEntityId(company.getId());
              convertAndSaveCompanyFields(body.getFieldName(), body.getFieldValue(), company, task);
            }
          }
        }
      }
    }
  }

  public void deleteDeal(TaskBody body, Date creationDate, AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    Company company = getCompanyByName(body.getCompanyName(), task);
    if (company != null) {
      //System.out.println("company id(delete)=>" + company.getId());
      Deal deal;
      Fund fund = getFundByShortName(body.getFundName(), task);
      if (fund != null) {
        deal = dealRepository.findDealByFundIdAndCompanyId(fund.getId(), company.getId());
        String currentStatus = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus()
            .getLabel();
        /*
         * //System.out.println("fetched deal===>" + deal.getId());
         * //System.out.println("fetched deal Current status ==>" + currentStatus);
         */
        if (currentStatus.equals("In Portfolio") || currentStatus.equals("Exited")) {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure(
              currentStatus + " deal can not be deleted: " + body.getFundName());
        } else {
          dealService.deleteDeal(deal.getId());
          task.setState(TaskStateEnum.SUCCESS);
        }
      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Fund not found: " + body.getFundName());
      }
    }

    AffinityTask savedTask = affinityTaskRepository.save(task);
    checkAndCreateNotification(savedTask);
  }

  public void createNewDeal(TaskBody body, Date creationDate, AffinityTask task)
      throws WorkflowDefinitionIsNotComplete, InvocationTargetException, IllegalAccessException {
    Fund fund = getFundByShortName(body.getFundName(), task);
    if (fund != null) {
      DealNameCheckDto dealNameCheck = new DealNameCheckDto();
      dealNameCheck.setFirstInvestmentId(fund.getId());
      dealNameCheck.setIsCoInvestment(false);
      dealNameCheck.setName(body.getCompanyName());
      /*
       * //System.out.println("checkDealExistence : fundId===>" + fund.getId());
       * //System.out.println("checkDealExistence : companyName===>" +
       * body.companyName); //System.out.println("checkDealExistence===>" +
       * dealService.checkNameExistence(dealNameCheck));
       */
      Long dealCount = dealRepository.countDealByFundIdAndCompanyName(fund.getId(),
          body.companyName);
      // //System.out.println("deal count===>" + dealCount);
      if (dealCount > 0) {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Combinaison Company/Fund already exists");
        //System.out.println("!!!!!!!!!!!!Deal already exist§§§§§");
      } else {
        saveNewDeal(body, fund, creationDate);
        task.setState(TaskStateEnum.SUCCESS);
      }
    } else {
      task.setState(TaskStateEnum.FAILURE);
      task.setReasonOfFailure("Fund not Found: " + body.getFundName());
    }
    AffinityTask savedTask = affinityTaskRepository.save(task);
    checkAndCreateNotification(savedTask);
  }

  @Transactional
  @Override
  public Map<String, Object> retryFailedTask(FailedTasksDto failedTaskDto)
      throws InvocationTargetException, IllegalAccessException, WorkflowDefinitionIsNotComplete,
      UserNotFoundException, DealNotFoundException, DealLifeCycleNotFoundException {
    Map<String, Object> result = new HashMap<String, Object>();
    AffinityTask task = affinityTaskRepository.findById(failedTaskDto.getId()).orElse(null);
    TaskBody body = toTaskBody(task.getBody());
    /*
     * //System.out.println(("** body.getCompanyName()===>" + body.getCompanyName()));
     * //System.out.println(("** task.geActionType()===>" + task.getActionType()));
     */
    if (task.getActionType() == ActionTypeEnum.DEAL_CREATION) {
      this.createNewDeal(body, task.getDate(), task);
    } else if (task.getActionType() == ActionTypeEnum.DEAL_DELETED) {
      this.deleteDeal(body, task.getDate(), task);
    } else if (body.getCompanyName() != null) {
      Company company = getCompanyByName(body.getCompanyName(), task);
      if (company != null) {
        //System.out.println("company id=>" + company.getId());
        Deal deal;
        if (body.getTargetEntity().equals("Deal")) {
          if (body.getFundName() != null) {
            Fund fund = getFundByShortName(body.getFundName(), task);
            if (fund != null) {
              deal = dealRepository.findDealByFundIdAndCompanyId(fund.getId(), company.getId());
              /*
               * //System.out.println("fetched deal===>" + deal.getId());
               * //System.out.println("fetched deal date ==>" + deal.getCreationDate());
               */
              task.setTargetEntityId(deal.getId());
              convertAndSaveDealFields(body.getFieldName(), body.fieldValue, deal, task);
            } else {
              task.setState(TaskStateEnum.FAILURE);
              task.setReasonOfFailure("Fund not : " + body.getFundName());
              affinityTaskRepository.save(task);
            }
          } else {
            // fetch all deals
            List<Deal> deals = dealRepository.findByCompanyId(company.getId());
            for (Deal d : deals) {
              task.setTargetEntityId(d.getId());
              convertAndSaveDealFields(body.getFieldName(), body.fieldValue, d, task);
            }
          }

        } else {// targetentity = company
          //System.out.println("------target Entity : Company -------");
          if (task.getActionType() == ActionTypeEnum.COMPANY_MODIFICATION) {
            companyRepository.updateName(company.getId(), body.getNewName());
            if (body.getDomain() != null) {
              companyRepository.updateWebsite(company.getId(), body.getDomain());
            }
            task.setState(TaskStateEnum.SUCCESS);
          } else {
            //System.out.println("field name==>" + body.getFieldName());
            task.setTargetEntityId(company.getId());
            convertAndSaveCompanyFields(body.getFieldName(), body.getFieldValue(), company, task);
          }
        }
      }
    }
    AffinityTask savedTask = affinityTaskRepository.save(task);
    List<Notification> notif = notificationRepository.findNotificationByRelatedEntityIdAndType(
        savedTask.getId(),
        NotificationTypeEnum.AFFINITY);
    if (notif != null) {
      notificationRepository.deleteNotificationByRelatedEntityIdAndType(savedTask.getId(),
          NotificationTypeEnum.AFFINITY);
    }
    checkAndCreateNotification(task);
    if (savedTask.getState().equals(TaskStateEnum.SUCCESS)) {
      result.put("isSuccessful", true);
    } else {
      result.put("isSuccessful", false);
      result.put("reasonOfFailure", task.getReasonOfFailure());
    }
    return result;
  }

  @Override
  public List<AffinityUserDto> getAffinityUsers() {
    List<AffinityUser> users = affinityUserRepository.findAllByEnabledIsTrue();
    List<AffinityUserDto> dto = new ArrayList<AffinityUserDto>();
    for (AffinityUser user : users) {
      dto.add(aiUserMapper.affinityUserToAffinityUserDto(user));
    }
    return dto;
  }

  @Transactional
  @Override
  public AffinityUserDto saveUser(AffinityUserDto user) {
    AffinityUser affinityUser = affinityUserRepository.save(user.toAffinityUser());
    return aiUserMapper.affinityUserToAffinityUserDto(affinityUser);
  }

  @Override
  public List<AffinityUserDto> saveUsers(List<AffinityUserDto> users) {
    List<AffinityUser> usersToBeSaved = new ArrayList<AffinityUser>();
    for (AffinityUserDto user : users) {
      usersToBeSaved.add(user.toAffinityUser());

    }
    return (List) affinityUserRepository.saveAll(usersToBeSaved);
  }

  @Override
  public void deleteAffinityUser(Long id) {
    affinityUserRepository.deleteById(id);
  }

  @Override
  public List<FailedTasksDto> getFailedWorkflowTasks(Principal principal)
      throws InvocationTargetException, IllegalAccessException, UserNotFoundException {
    List<FailedTasksDto> failedTasksDtoList = new ArrayList<FailedTasksDto>();

    if (principal != null) {
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      if (affinityUserRepository.findByUser(user).size() > 0) {
        for (AffinityTask task : affinityTaskRepository
            .findAffinityTaskByStateAndFieldNameOrderByDateDesc(TaskStateEnum.FAILURE, "Status")) {
          failedTasksDtoList.add(toFailedTask(task));
        }
      }
    } else {
      throw new UserNotFoundException();
    }
    return failedTasksDtoList;
  }

  public Deal saveNewDeal(TaskBody body, Fund fund, Date creationDate)
      throws WorkflowDefinitionIsNotComplete {
    Company companyToSave = new Company();
    companyToSave.setName(body.getCompanyName());
    companyToSave.setShortName(body.getCompanyName());
    if (body.getDomain() != null) {
      companyToSave.setWebsite(body.getDomain());
    }

    FicheESG ficheESG = ficheESGRepository.save(new FicheESG());
    companyToSave.setFicheESG(ficheESG);
    companyToSave.setCompanyStatus(CompanyStatusEnum.PIPELINE);
    // init company status
    companyToSave.setDynamicCompanyStatus(CompanyDynamicStatusEnum.NONE);
    companyToSave.setIdentificationYear(creationDate.getYear() + IDENTIFICATION_YEAR_OFFSET);
    Company company = companyRepository.save(companyToSave);
    AfricinvestEntitySummary companySummary = new AfricinvestEntitySummary(company.getId(),
        company.getShortName(),
        AfricinvestEntityEnumType.COMPANY, company.getDynamicCompanyStatus().toString());
    companySummary.setAfricinvestEntity(company);
    companySummary.setExtraDetails(new CompanyExtraDetails(company));
    africinvestEntitySummaryRepository.save(companySummary);

    Deal dealDom = new Deal();
    dealDom.setInvestmentTypeParameter(
        investmentTypeParameterRepository.findInvestmentTypeParameterByInvestmentType(
            DealTypeEnum.INITIALINV));
    dealDom.setConfidential(false);
    dealDom.setCreationDate(creationDate);

    dealDom.setCompany(company);

    Deal deal = dealRepository.save(dealDom);

    // deal LifeCycle Mgt
    DealLifeCycle process = new DealLifeCycle();
    process.setDeal(deal);
    process.setDefaultStaus();
    process.getHistory().put(process.getCurrentStatus().getName(), new Date());
    process = dealLifeCycleRepository.save(process);

    // dynamic LifeCycle Mgt
    try {
      WorkflowDefinitionDto workflowDefinitionDto = transitionWorkflowService.getLastWorkflowDefinition();
      WorkflowDefinition lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(
          workflowDefinitionDto);
      if (!workflowService.hasCompleteDefinition(lastWorkflowDefinition)) {
        throw new WorkflowDefinitionIsNotComplete();
      }
      DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
      WorkflowInstance workflowInstance = new WorkflowInstance();
      Status initStat = lastWorkflowDefinition.getStatusGroup().getFirst();
      //System.out.println(initStat.getLabel());
      // init currentStatus then save workflowInstance;
      workflowInstance.setCurrentStatus(initStat);
      workflowInstance.addHistory(initStat.getLabel(), new Date());
      workflowInstanceRepository.save(workflowInstance);
      dynamicLifeCycle.setWorkflowInstance(workflowInstance);
      dynamicLifeCycle.setDeal(deal);
      dynamicLifeCycle.setWorkflowDefinition(lastWorkflowDefinition);
      deal.setDynamicLifeCycle(dynamicLifeCycle);
      dynamicLifeCycleRepository.save(dynamicLifeCycle);
      DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();
      dynamicDealTeam.setDeal(deal);
      dynamicDealTeam.setTeamDefinition(
          lastWorkflowDefinition.getCustomWorkflow().getTeamDefinition());
      deal.setDynamicDealTeam(dynamicDealTeam);
      dynamicDealTeamRepository.save(dynamicDealTeam);
    } catch (WorkflowDefinitionNotFoundException e) {
      logger.error("An error occurred", e);
    }

    // save investing entities
    InvestmentEntity secondInvestment = null;
    InvestmentEntity firstInvestment = new InvestmentEntity();
    firstInvestment.setInvestmentEntity(fund);
    firstInvestment.setInvestmentSize(0.0);

    firstInvestment = investmentEntityRepository.save(firstInvestment);
    deal.setFirstInvestment(firstInvestment);
    /*
     * Fund fund =
     * fundRepository.findById(firstInvestment.getInvestmentEntity().getId());
     */
    List<String> emails = new ArrayList<String>();
    if (fund.getTeam() != null) {
      emails.add(fund.getTeam().getEmail());
      iMailSender.sendEmailCreationDeal(companyMapper.companyToCompanyDto(company),
          fund.getShortName(),
          emails);
    }

    DynamicDealTeam dynamicDealTeamToSave = new DynamicDealTeam();
    // save dynamic deal team
    List<TeamMemberInstance> teamMemberInstanceList = new ArrayList<>();
    teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
    dynamicDealTeamToSave.addTeamMemberInstances(teamMemberInstanceList);
    dynamicDealTeamToSave.setDeal(deal);
    deal.setDynamicDealTeam(dynamicDealTeamToSave);
    dynamicDealTeamRepository.save(dynamicDealTeamToSave);
    return deal;
  }

  public void resolveAndSaveConflictingFields(String fieldName, String fieldValue,
      AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    String conflictingFieldName = conflictingFieldsMap.get(fieldName);
    ConflictingFields rst = conflictingFieldsRepository.findByTargetEntityIdAndFieldName(
        task.getTargetEntityId(),
        conflictingFieldName);

    if (fieldName.equals("Description (Crunchbase)")) {
      Company cmp = dealRepository.findById(task.getTargetEntityId()).orElse(null).getCompany();
      String businessDescription = cmp.getBusinessDescription();
      if (businessDescription != null) {
        List<ConflictingFields> conflictingDescriptionList = conflictingFieldsRepository
            .findByFieldNameAndValue(task.getTargetEntityId(), conflictingFieldName,
                businessDescription);
        if (conflictingDescriptionList == null || conflictingDescriptionList.isEmpty()) {
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
            conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                conflictingFieldName, null);
          } else {
            conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                conflictingFieldName, fieldValue);
          }

          return;
        }
      }
      if (rst != null) {
        String pitchbookValue = rst.getPitchbookValue() != null ? rst.getPitchbookValue() : "";
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
              conflictingFieldName,
              null);
          // dealRepository.updateDescription(task.getTargetEntityId(),
          // rst.getPitchbookValue());
          companyRepository.updateBusinessDescription(cmp.getId(), rst.getPitchbookValue());
        } else {
          if (pitchbookValue.length() < fieldValue.length()) {
            // dealRepository.updateDescription(task.getTargetEntityId(), fieldValue);
            companyRepository.updateBusinessDescription(cmp.getId(), fieldValue);
          }
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
              conflictingFieldName,
              fieldValue);
        }
      } else {
        ConflictingFields c = new ConflictingFields();
        c.setTargetEntity("DEAL");
        c.setTargetEntityId(task.getTargetEntityId());
        c.setCrunchBaseValue(fieldValue);
        c.setFieldName(conflictingFieldName);
        conflictingFieldsRepository.save(c);
        // dealRepository.updateDescription(task.getTargetEntityId(), fieldValue);
        companyRepository.updateBusinessDescription(cmp.getId(), fieldValue);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Description (PitchBook)")) {
      Company cmp = dealRepository.findById(task.getTargetEntityId()).orElse(null).getCompany();
      String businessDescription = cmp.getBusinessDescription();
      if (businessDescription != null) {
        List<ConflictingFields> conflictingDescriptionList = conflictingFieldsRepository
            .findByFieldNameAndValue(task.getTargetEntityId(), conflictingFieldName,
                businessDescription);
        if (conflictingDescriptionList == null || conflictingDescriptionList.isEmpty()) {
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
            conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                conflictingFieldName,
                null);
          } else {
            conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                conflictingFieldName,
                fieldValue);
          }
          return;
        }
      }
      if (rst != null) {
        String crunchbaseValue = rst.getCrunchBaseValue() != null ? rst.getCrunchBaseValue() : "";
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
              conflictingFieldName,
              null);
          companyRepository.updateBusinessDescription(cmp.getId(), rst.getCrunchBaseValue());
        } else {
          if (crunchbaseValue.length() <= fieldValue.length()) {
            companyRepository.updateBusinessDescription(cmp.getId(), fieldValue);
          }
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
              conflictingFieldName,
              fieldValue);
        }
      } else {
        ConflictingFields c = new ConflictingFields();
        c.setTargetEntity("DEAL");
        c.setTargetEntityId(task.getTargetEntityId());
        c.setPitchbookValue(fieldValue);
        c.setFieldName(conflictingFieldName);
        conflictingFieldsRepository.save(c);
        companyRepository.updateBusinessDescription(cmp.getId(), fieldValue);
      }
      task.setState(TaskStateEnum.SUCCESS);
    }
    if (fieldName.equals("Investment Stage (PitchBook)")) {
      Parameter value;
      List<Parameter> operationTypes = parameterRepository
          .findParameterByValueAndType(convertParameterValue(fieldValue),
              ParameterTypeEnum.OPERATION_TYPE);
      if (operationTypes.isEmpty()) {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Parameter not found(Operation Type): " + fieldValue);
      } else {
        value = operationTypes.get(0);
        if (rst != null) {
          String crunchbaseValue = rst.getCrunchBaseValue() != null ? rst.getCrunchBaseValue() : "";
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
            conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                conflictingFieldName,
                null);
            if (rst.getCrunchBaseValue() != null) {
              List<Parameter> operationTypesCrunchBase = parameterRepository.findParameterByValueAndType(
                  convertParameterValue(crunchbaseValue), ParameterTypeEnum.OPERATION_TYPE);
              if (operationTypesCrunchBase.isEmpty()) {
                task.setState(TaskStateEnum.FAILURE);
                task.setReasonOfFailure("Parameter not found(Operation Type): " + fieldValue);
              } else {
                dealRepository.updateOperationType(task.getTargetEntityId(),
                    operationTypesCrunchBase.get(0));
                task.setState(TaskStateEnum.SUCCESS);
              }
            } else {
              dealRepository.updateOperationType(task.getTargetEntityId(), null);
              task.setState(TaskStateEnum.SUCCESS);
            }

          } else {
            if (crunchbaseValue.length() <= fieldValue.length()) {
              dealRepository.updateOperationType(task.getTargetEntityId(), value);
              task.setState(TaskStateEnum.SUCCESS);
            }
            conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                conflictingFieldName,
                fieldValue);
          }
        } else {
          ConflictingFields c = new ConflictingFields();
          c.setTargetEntity("DEAL");
          c.setTargetEntityId(task.getTargetEntityId());
          c.setPitchbookValue(fieldValue);
          c.setFieldName(conflictingFieldName);
          conflictingFieldsRepository.save(c);
          dealRepository.updateOperationType(task.getTargetEntityId(), value);
          task.setState(TaskStateEnum.SUCCESS);
        }
      }
    }
    if (fieldName.equals("Investment Stage (Crunchbase)")) {
      Parameter value;
      List<Parameter> operationTypes = parameterRepository
          .findParameterByValueAndType(convertParameterValue(fieldValue),
              ParameterTypeEnum.OPERATION_TYPE);
      if (operationTypes.isEmpty()) {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Parameter not found(Operation Type): " + fieldValue);
      } else {
        value = operationTypes.get(0);
        if (rst != null) {
          String pitchbookValue = rst.getPitchbookValue() != null ? rst.getPitchbookValue() : "";
          if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
            conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                conflictingFieldName, null);
            if (rst.getCrunchBaseValue() != null) {
              List<Parameter> operationTypespitchBook = parameterRepository.findParameterByValueAndType(
                  convertParameterValue(pitchbookValue), ParameterTypeEnum.OPERATION_TYPE);
              if (operationTypespitchBook.isEmpty()) {
                task.setState(TaskStateEnum.FAILURE);
                task.setReasonOfFailure("Parameter not found(Operation Type): " + fieldValue);
              } else {
                dealRepository.updateOperationType(task.getTargetEntityId(),
                    operationTypespitchBook.get(0));
                task.setState(TaskStateEnum.SUCCESS);

              }
            } else {
              dealRepository.updateOperationType(task.getTargetEntityId(), null);
              task.setState(TaskStateEnum.SUCCESS);

            }

          } else {
            if (pitchbookValue.length() < fieldValue.length()) {
              dealRepository.updateOperationType(task.getTargetEntityId(), value);
              task.setState(TaskStateEnum.SUCCESS);
            }
            conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                conflictingFieldName, fieldValue);
          }
        } else {
          ConflictingFields c = new ConflictingFields();
          c.setTargetEntity("DEAL");
          c.setTargetEntityId(task.getTargetEntityId());
          c.setCrunchBaseValue(fieldValue);
          c.setFieldName(conflictingFieldName);
          conflictingFieldsRepository.save(c);
          dealRepository.updateOperationType(task.getTargetEntityId(), value);
          task.setState(TaskStateEnum.SUCCESS);
        }
      }
    }
    if (fieldName.equals("Number of Employees (Crunchbase)")) {
      String value = fieldValue.split(RegexConstants.DOT_SPLIT)[0];
      if (rst != null) {
        String pitchbookValue = rst.getPitchbookValue() != null ? rst.getPitchbookValue() : "0";
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
              conflictingFieldName,
              null);
          companyRepository.updateNumberOfEmployees(task.getTargetEntityId(),
              Long.valueOf(pitchbookValue));
          task.setState(TaskStateEnum.SUCCESS);
        } else {
          if (rst.getPitchbookValue() != null) {
            Long nbOfEmployee = (Long.valueOf(pitchbookValue) + Long.valueOf(value)) / DIVISOR_FOR_EMPLOYEE_COUNT;
            companyRepository.updateNumberOfEmployees(task.getTargetEntityId(), nbOfEmployee);
            task.setState(TaskStateEnum.SUCCESS);
          } else {
            companyRepository.updateNumberOfEmployees(task.getTargetEntityId(),
                Long.valueOf(value));
            task.setState(TaskStateEnum.SUCCESS);
          }
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
              conflictingFieldName,
              value);
        }

      } else {
        ConflictingFields c = new ConflictingFields();
        c.setTargetEntity("COMPANY");
        c.setTargetEntityId(task.getTargetEntityId());
        c.setCrunchBaseValue(value);
        c.setFieldName(conflictingFieldName);
        conflictingFieldsRepository.save(c);
        companyRepository.updateNumberOfEmployees(task.getTargetEntityId(), Long.valueOf(value));
        task.setState(TaskStateEnum.SUCCESS);
      }
    }
    if (fieldName.equals("Number of Employees (PitchBook)")) {
      String value = fieldValue.split(RegexConstants.DOT_SPLIT)[0];
      //System.out.println(" nb odf employee pitch book value==>" + value);
      if (rst != null) {
        String crunchbaseValue = rst.getCrunchBaseValue() != null ? rst.getCrunchBaseValue() : "0";
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
              conflictingFieldName,
              null);
          companyRepository.updateNumberOfEmployees(task.getTargetEntityId(),
              Long.valueOf(crunchbaseValue));
          task.setState(TaskStateEnum.SUCCESS);
        } else {
          if (rst.getCrunchBaseValue() != null) {
            Long nbOfEmployee = (Long.valueOf(crunchbaseValue) + Long.valueOf(value)) / DIVISOR_FOR_EMPLOYEE_COUNT;
            companyRepository.updateNumberOfEmployees(task.getTargetEntityId(), nbOfEmployee);
            task.setState(TaskStateEnum.SUCCESS);
          } else {
            companyRepository.updateNumberOfEmployees(task.getTargetEntityId(),
                Long.valueOf(value));
            task.setState(TaskStateEnum.SUCCESS);
          }
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
              conflictingFieldName,
              value);
        }
      } else {
        ConflictingFields c = new ConflictingFields();
        c.setTargetEntity("COMPANY");
        c.setTargetEntityId(task.getTargetEntityId());
        c.setPitchbookValue(value);
        c.setFieldName(conflictingFieldName);
        conflictingFieldsRepository.save(c);
        companyRepository.updateNumberOfEmployees(task.getTargetEntityId(), Long.valueOf(value));
      }
    }
    if (fieldName.equals("Location (Crunchbase)")) {
      //System.out.println(" fieldValue(location crunchbase)==>" + fieldValue);
      int size = fieldValue.split("_").length;
      String country = fieldValue.split("_")[0];
      String address = null;
      if (size > 1) {
        address = fieldValue.split("_")[1];
      }
      if (country != null) {
        List<Location> countries = locationRepository.findByGenericName(country);
        if (countries != null && countries.size() > 0) {
          if (rst != null) {
            if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
              conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                  conflictingFieldName, null);
              if (rst.getPitchbookValue() != null) {
                List<Location> countriesPitchBook = locationRepository
                    .findByGenericName(rst.getPitchbookValue());
                if (countriesPitchBook != null && countriesPitchBook.size() > 0) {
                  companyRepository.updateCountry(task.getTargetEntityId(),
                      countriesPitchBook.get(0));
                }
                task.setState(TaskStateEnum.SUCCESS);
              } else {
                companyRepository.updateCountry(task.getTargetEntityId(), null);
                task.setState(TaskStateEnum.SUCCESS);
              }

            } else {
              companyRepository.updateCountry(task.getTargetEntityId(), countries.get(0));
              task.setState(TaskStateEnum.SUCCESS);
              conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(),
                  conflictingFieldName, country);
            }

          } else {
            ConflictingFields c = new ConflictingFields();
            c.setTargetEntity("COMPANY");
            c.setTargetEntityId(task.getTargetEntityId());
            c.setCrunchBaseValue(country);
            c.setFieldName(conflictingFieldName);
            conflictingFieldsRepository.save(c);
            companyRepository.updateCountry(task.getTargetEntityId(), countries.get(0));
            task.setState(TaskStateEnum.SUCCESS);
          }
        } else {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure("Country not found: " + country);
        }
      } else {

        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure(" Format not supported");
      }

      ConflictingFields rstAddress = conflictingFieldsRepository
          .findByTargetEntityIdAndFieldName(task.getTargetEntityId(), "Address");

      if (rstAddress != null) {
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(), "Address",
              null);
          String pitchBookAddress = conflictingFieldsRepository
              .findByTargetEntityIdAndFieldName(task.getTargetEntityId(), "Address")
              .getPitchbookValue();
          if (pitchBookAddress != null) {
            companyRepository.updateAddress(task.getTargetEntityId(), pitchBookAddress);
          } else {
            companyRepository.updateAddress(task.getTargetEntityId(), null);
          }
        } else {
          companyRepository.updateAddress(task.getTargetEntityId(), address);
          conflictingFieldsRepository.updateCrunchBaseValue(task.getTargetEntityId(), "Address",
              address);
        }
      } else {
        if (address != null) {

          ConflictingFields conflictedAddress = new ConflictingFields();
          conflictedAddress.setTargetEntity("COMPANY");
          conflictedAddress.setTargetEntityId(task.getTargetEntityId());
          conflictedAddress.setCrunchBaseValue(address);
          conflictedAddress.setFieldName("Address");
          conflictingFieldsRepository.save(conflictedAddress);
          companyRepository.updateAddress(task.getTargetEntityId(), address);
          // task.setState(TaskStateEnum.SUCCESS);
        }

      }

    }
    if (fieldName.equals("Location (PitchBook)")) {
      //System.out.println(" fieldValue(location pitchbook)==>" + fieldValue);
      int size = fieldValue.split("_").length;
      String country = fieldValue.split("_")[0];
      String address = null;
      if (size > 1) {
        address = fieldValue.split("_")[1];
      }

      if (country != null) {
        List<Location> countries = locationRepository.findByGenericName(country);
        if (countries != null && countries.size() > 0) {
          if (rst != null) {
            if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
              //System.out.println("***Field value delet location pitch book");
              conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                  conflictingFieldName, null);

              if (rst.getCrunchBaseValue() != null) {
                List<Location> countriesCrunchBase = locationRepository
                    .findByGenericName(rst.getCrunchBaseValue());
                if (countriesCrunchBase != null && countriesCrunchBase.size() > 0) {
                  companyRepository.updateCountry(task.getTargetEntityId(),
                      countriesCrunchBase.get(0));

                } else {
                  companyRepository.updateCountry(task.getTargetEntityId(), null);
                }
                task.setState(TaskStateEnum.SUCCESS);
              } else {
                companyRepository.updateCountry(task.getTargetEntityId(), null);
                task.setState(TaskStateEnum.SUCCESS);
              }
            } else {
              companyRepository.updateCountry(task.getTargetEntityId(), countries.get(0));
              conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(),
                  conflictingFieldName, country);
              task.setState(TaskStateEnum.SUCCESS);
            }
          } else {
            ConflictingFields c = new ConflictingFields();

            c.setTargetEntity("COMPANY");
            c.setTargetEntityId(task.getTargetEntityId());
            c.setPitchbookValue(country);
            c.setFieldName(conflictingFieldName);
            conflictingFieldsRepository.save(c);
            companyRepository.updateCountry(task.getTargetEntityId(), countries.get(0));
            task.setState(TaskStateEnum.SUCCESS);
          }
        } else {
          task.setState(TaskStateEnum.FAILURE);
          task.setReasonOfFailure("Country not found : " + country);
        }
      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Format not supported");
      }
      /** Address **/

      ConflictingFields rstAddress = conflictingFieldsRepository
          .findByTargetEntityIdAndFieldName(task.getTargetEntityId(), "Address");
      if (rstAddress != null) {
        if (task.getActionType() == ActionTypeEnum.FIELD_VALUE_DELETED) {
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(), "Address",
              null);
          String crunchBaseAddress = conflictingFieldsRepository
              .findByTargetEntityIdAndFieldName(task.getTargetEntityId(), "Address")
              .getCrunchBaseValue();
          if (crunchBaseAddress != null) {
            companyRepository.updateAddress(task.getTargetEntityId(), crunchBaseAddress);
          } else {
            companyRepository.updateAddress(task.getTargetEntityId(), null);
          }
        } else {
          companyRepository.updateAddress(task.getTargetEntityId(), address);
          conflictingFieldsRepository.updatePitchbookValue(task.getTargetEntityId(), "Address",
              address);
        }
      } else {
        if (address != null) {
          ConflictingFields conflictedAddress = new ConflictingFields();
          conflictedAddress.setTargetEntity("COMPANY");
          conflictedAddress.setTargetEntityId(task.getTargetEntityId());
          conflictedAddress.setPitchbookValue(address);
          conflictedAddress.setFieldName("Address");
          conflictingFieldsRepository.save(conflictedAddress);
          companyRepository.updateAddress(task.getTargetEntityId(), address);
          // task.setState(TaskStateEnum.SUCCESS);
        }
      }

    }
    AffinityTask savedTask = affinityTaskRepository.save(task);
    checkAndCreateNotification(savedTask);
  }

  Company getCompanyByName(String name, AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    Company company = null;
    AffinityTask savedTask = null;
    if (name != null) {
      List<Company> companies = companyRepository.findByName(name);
      if (companies.size() == 0) {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Company not found: " + name);
        savedTask = affinityTaskRepository.save(task);
      } else if (companies.size() == 1) {
        company = companies.get(0);
      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Duplicated Company : " + name);
        savedTask = affinityTaskRepository.save(task);
      }

    } else {
      task.setState(TaskStateEnum.FAILURE);
      task.setReasonOfFailure("Company not found: " + name);
      savedTask = affinityTaskRepository.save(task);
    }
    if (savedTask != null) {
      checkAndCreateNotification(savedTask);
    }
    return company;
  }

  Fund getFundByShortName(String shortName, AffinityTask task) {
    //System.out.println("fund shortname==>" + shortName);
    Fund fund = null;
    if (shortName != null) {
      List<Fund> funds = fundRepository.findByShortName(shortName);
      if (funds.isEmpty()) {
        /// exception fund name not found
      } else if (funds.size() == 1) {
        fund = funds.get(0);
      } else {
        task.setState(TaskStateEnum.FAILURE);
        task.setReasonOfFailure("Duplicated Fund : " + shortName);
      }

    }
    return fund;
  }

  AffinityTask toAffinityTask(JSONObject receivedTask)
      throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
    AffinityTask task = new AffinityTask();
    String body = (String) receivedTask.get("body");
    task.setActionType(actionTypeMap.get(receivedTask.get("actionType")));
    task.setBody(body);
    TaskBody convertedBody = toTaskBody(task.getBody());
    if (convertedBody.getFieldName() != null) {
      task.setFieldName(convertedBody.getFieldName());
    }

    SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
    SimpleDateFormat output = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    Date d = null;
    try {
      d = dateformat.parse((String) receivedTask.get("creationDate"));
      String formattedDate = output.format(d);
      task.setDate(output.parse(formattedDate));
    } catch (ParseException e) {
      logger.error("An error occurred", e);
    }

    return task;
  }

  TaskBody toTaskBody(String body) throws InvocationTargetException, IllegalAccessException {
    // //System.out.println("to TaskBody : body ===>"+body);
    TaskBody taskBody = new TaskBody();
    body = body.substring(1, body.length() - 1);
    String[] parts = body.split(";");
    for (String part : parts) {
      String[] keyValue = part.split("=");
      taskBodyMethodMap.get(keyValue[0]).invoke(taskBody, keyValue[1]);
    }
    if (taskBody.getFieldName() != null && (taskBody.getFieldName().equals("Location (Crunchbase)")
        || taskBody.getFieldName().equals(("Location (PitchBook)")))) {

      Map<String, String> locationMap = new HashMap<String, String>();
      String[] values = parts[1].substring(PARTS_SUBSTRING_OFFSET).split(",");
      String lastKey = "";
      for (String address : values) {
        if (address.indexOf("=") > 0) {
          locationMap.put(address.split("=")[0], address.split("=")[1]);
          lastKey = address.split("=")[0];
        } else {
          locationMap.put(lastKey, locationMap.get(lastKey).concat("," + address));
        }

      }

      String fullAddress = "";
      if (!locationMap.get("street_address").equals("null")) {
        fullAddress = fullAddress.concat(locationMap.get("street_address") + ",");
      }
      if (!locationMap.get(" city").equals("null")) {
        fullAddress = fullAddress.concat(locationMap.get(" city") + ",");
      }
      if (!locationMap.get(" state").equals("null")) {
        fullAddress = fullAddress.concat(locationMap.get(" state"));
      }
      taskBody.setFieldValue(locationMap.get(" country") + "_" + fullAddress);
    }
    return taskBody;
  }

  @Override
  public List<FailedTasksDto> getFailedTasks()
      throws InvocationTargetException, IllegalAccessException {
    List<FailedTasksDto> failedTasksDto = new ArrayList<FailedTasksDto>();
    for (AffinityTask task : affinityTaskRepository.findAffinityTaskByStateOrderByDateDesc(
        TaskStateEnum.FAILURE)) {
      failedTasksDto.add(toFailedTask(task));
    }
    return failedTasksDto;
  }

  public FailedTasksDto toFailedTask(AffinityTask task)
      throws InvocationTargetException, IllegalAccessException {
    FailedTasksDto dto = new FailedTasksDto();
    if (task.getId() != null) {
      dto.setId(task.getId());
    }
    if (task.getActionType() != null) {
      dto.setActionType(task.getActionType().toString());
    }
    if (task.getReasonOfFailure() != null) {
      dto.setReasonOfFailure(task.getReasonOfFailure());
    }
    if (task.getBody() != null) {
      TaskBody body = toTaskBody(task.getBody());
      if (body.getFieldName() != null) {
        dto.setFieldName(body.getFieldName());
      }
      if (body.getTargetEntity() == null) {// deal creation
        dto.setRelatedTo(body.getCompanyName() + "/" + body.getFundName());
      } else {
        if (body.getTargetEntity().equals("Company")) {
          dto.setRelatedTo(body.getCompanyName());
        }
        if (body.getTargetEntity().equals("Deal")) {
          dto.setRelatedTo(body.getCompanyName() + "_" + body.getFundName());
        }
      }

    }

    return dto;
  }

  void updateDeal(Long dealId, AIUser owner) {
    Deal saveDeal = dealRepository.findById(dealId).get();
    Set dealOwners = new HashSet();
    dealOwners.add(owner);
    saveDeal.setDealOwners(dealOwners);
    dealRepository.save(saveDeal);

  }
}

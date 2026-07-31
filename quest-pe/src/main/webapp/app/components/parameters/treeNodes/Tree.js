app.service('Tree',['$rootScope','$window',function($rootScope,$window){
	var editable=false;
	var addable = false;
	var removable=false;
	var roles=[];
	roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if(roles==null){
		roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<roles.length;i++){
		if(roles[i]=="editParameters"){
			editable=true;
		}
		if(roles[i]=="addParameters"){
			addable=true;
		}
		if(roles[i]=="removeParameters"){
			removable=true;
		}
	}
	
	return {
		getTreeStructure : function(){
			return [
				{'title' : 'General',
					'nodes' : [ {
					'title' : 'Region',
					'code':'regions',
					'level':'LR1',
					'role' : 'parent',
					'addable':addable,
					'editable':false,
					'model':$rootScope.regions = [],
					'nodes' : []
					},{
						'title': 'Offices',
						'code':'offices',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.Offices = [],
						'nodes': []
					}]
				},
					
				{'title' : 'Activity',
					'nodes' : [{
					'title' : 'Activity Type',
					'code':'activityTypes',
					'role' : 'parent',
					'addable':addable,
					'editable':false,
					'model':$rootScope.activityType = [],
					'nodes' : []
					}]
				},
				
				{'title': 'Relation',
					'nodes': [{
						'title': 'Relation Type',
						'code':'relationType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.relationType = [],
						'nodes': []
					},{
						'title': 'Role',
						'code':'relationRole',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.relationRole = [],
						'nodes': []
					}]
				}, 
				
				{'title': 'Contact',
					'nodes': [{
						'title': 'Contact Type',
						'code':'contactType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.contactType = [],
						'nodes': []
					},{
						'title': 'Contact Importance',
						'code':'contactImportance',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.contactImportance = [],
						'nodes': []
					},{
						'title': 'Other Company Type',
						'code':'otherCompanyType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.otherType = [],
						'nodes': []
					}]
				},
				
				{'title': 'Status',
					'nodes': [{
						'title': 'Fund Status',
						'code':'fundStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.fundStatus = [],
						'nodes': []
					},{
						'title': 'Company Status',
						'code':'companyStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.companyStatus = [],
						'nodes': []
					},{
						'title': 'Deal Status',
						'code':'dealStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.dealStatus = [],
						'nodes': []
					},{
						'title': 'Contact Status',
						'code':'contactStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.contactStatus = [],
						'nodes': []
					},{
						'title': 'Investor Status',
						'code':'investorStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.invastorStatus = [],
						'nodes': []
					}]
				},
				
				{'title': 'Deal',
					'nodes': [{
						'title': 'Role Relation',
						'code':'dealRoleRelation',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.roleRelation = [],
						'nodes': []
					},{
						'title': 'Deal Sub-Status',
						'code':'dealSubStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.deaSubSTatus = [],
						'nodes': []
					},{
						'title': 'Probability of closing',
						'code':'probabilityOfClosing',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.probability = [],
						'nodes': []
					},{
						'title': 'Deal Quality',
						'code':'dealQuality',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.dealQuality = [],
						'nodes': []
					},{
						'title': 'Investment Type',
						'code':'investmentType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.investmentType = [],
						'nodes': []
					},{
						'title': 'Deal Source Type',
						'code':'dealSourceType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.dealSourceType = [],
						'nodes': []
					},{
						'title': 'IC Approval',
						'code':'icApproval',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.icApproval = [],
						'nodes': []
					},{
						'title': 'Fund Role',
						'code':'fundRole',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.fundRole = [],
						'nodes': []
					},{
						'title': 'Operation Type',
						'code':'operationType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.operationType = [],
						'nodes': []
					},{
						'title': 'Stage at Entry',
						'code':'stageAtEntry',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.stage = [],
						'nodes': []
					},{
						'title': 'Investement Cashflow Type',
						'code':'investementCashflowType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.investementCashflowType = [],
						'nodes': []
					},{
						'title': 'Africinvest Sector',
						'code':'africinvestSector',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.africinvestSector = [],
						'nodes': []
					},{
						'title': 'Exit',
						'code':'exit',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.icExit = [],
						'nodes': []
					},{
						'title': 'Fund Raising Temperature',
						'code':'temperature',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.temperature = [],
						'nodes': []
					},{
						'title': 'Deal Temperature',
						'code':'hotDeal',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.hotDeal = [],
						'nodes': [],
						'isHotDeal':true,
					}]
				}, 
				
				{'title': 'Company',
					'nodes': [{
						'title': 'Sector',
						'level': 'L0',
						'code':'sectors',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.sectorTab = [],
						'nodes': []
					},{
						'title': 'Alert Type',
						'code':'alertType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.alertType = [],
						'nodes': []
					},{
						'title': 'Meeting Type',
						'code':'meetingType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.meetingType = [],
						'nodes': []
					},{
						'title': 'Receivable Type',
						'code':'receivableType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.receivableType = [],
						'nodes': []
					},{
						'title': 'Status Receivable Validation',
						'code':'statusReceivableValidation',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.relationType = [],
						'nodes': []
					},{
						'title': 'Status Receivable Payment',
						'code':'statusReceivablePayment',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.sReceivableType = [],
						'nodes': []
					},{
						'title': 'Financial Status',
						'code':'financialStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.financialStatusType = [],
						'nodes': []
					},{
						'title': 'Financial Type',
						'code':'financialType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.financialType = [],
						'nodes': []
					},{
						'title': 'Financial Sector',
						'code':'financialSector',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.financialSector = [],
						'nodes': []
					},{
						'title': 'Company Legal Form',
						'code':'companyLegalForm',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.companyLegalFormType = [],
						'nodes': []
					},{
						'title': 'Exit Type',
						'code':'exitType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.exitType = [],
						'nodes': []
					},{
						'title': 'Shareholding Type',
						'code':'shareholdingType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.shareholdingType = [],
						'nodes': []
					},{
						'title': 'Monitoring Category',
						'code':'monitoringCategory',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.monitoringCategory = [],
						'nodes': []
					}]
				}, 
				
				{'title': 'ESG',
					'nodes': [{
						'title': 'ESG Category',
						'code':'esgcategory',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.categoryType = [],
						'nodes': []
					},{
						'title': 'ESG Assessment',
						'code':'esgassessment',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.assessmentType = [],
						'nodes': []
					},{
						'title': 'ESG Standerd Performance',
						'code':'esgstandardPerformance',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.esgStandardPerformance = [],
						'nodes': []
					},{
						'title': 'Severity ESG AP',
						'code':'severityESGAp',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.severityESG = [],
						'nodes': []
					},{
						'title': 'Risk Level',
						'code':'riskLevels',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.riskLevels = [],
						'nodes': []
					},{
						'title': 'Completion Indicator',
						'code':'completionIndicator',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.completionIndicator = [],
						'nodes': []
					},{
						'title': '% Realization',
						'code':'percentRealization',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.realization = [],
						'nodes': []
					},{
						'title': 'Enhancement Type',
						'code':'enhancementType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.enhancementType = [],
						'nodes': []
					},{
						'title': 'Incident Type',
						'code':'incidentType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.incidentType = [],
						'nodes': []
					},{
						'title': 'Incident Severity',
						'code':'incidentSeverity',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.incidentSeverity = [],
						'nodes': []
					},{
						'title': 'Accident Type',
						'code':'accidentIndicator',
						'role':'parent',
						'editable':false,
						'model':$rootScope.accidentIndicator = [],
						'nodes': []
					}]
				}, 
				
				{'title': 'Investor',
					'nodes': [{
						'title': 'Vehicle Type',
						'code':'vehicleType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.vehicleType = [],
						'nodes': []
					},{
						'title': 'Investor Category',
						'code':'investorCategory',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.investorCat = [],
						'nodes': []
					},{
						'title': 'Investor Cashflow Type',
						'code':'investorCashflowType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.iCType = [],
						'nodes': []
					},{
						'title': 'Investor KYC Risk',
						'code':'kycRisk',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.kycRisk = [],
						'nodes': []
					}]
				}, 
				
				{'title': 'Fund',
					'nodes': [{
						'title': 'Fund Type',
						'code':'fundType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.funndType = [],
						'nodes': []
					},{
						'title': 'Legal Form',
						'code':'legalForm',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.legalForm = [],
						'nodes': []
					},{
						'title': 'Closing Type',
						'code':'closingType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.closingType = [],
						'nodes': []
					},{
						'title': 'Fund Raising Status',
						'code':'fundRaisingStatus',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.fundRaisingStatus = [],
						'nodes': []
					},{
						'title': 'Valuation Methods',
						'code':'valuationMethod',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.valuationMethod = [],
						'nodes': []
					},{
						'title': 'Event Type',
						'code':'eventType',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.eventType = [],
						'nodes': []
					}]
				}, 
				
				{'title': 'Forex',
					'nodes': [{
						'title': 'Currency List',
						'code':'currencies',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.currencyList = [],
						'nodes': []
					},{
						'title': 'Reference Currency',
						'code':'referenceCurrency',
						//'role':'parent',
						'editable':false,
						'model':$rootScope.referenceCurrency = [],
						'nodes': []
					},{
						'title': 'Date',
						'code':'forex',
						'role':'parent',
						'addable':addable,
						'editable':false,
						'model':$rootScope.datevar = [],
						'nodes': []
					}]
				}];
		},
		getNodesStructure : function(){
			var nodesStructure = {};
			nodesStructure.nodeDataBase={
					'id':'',
					'type':'',
					'value':''
			}
			nodesStructure.nodeDataBaseSector={
					'id':'',
					'name':'',
					'groupIdustries':[]
			}
			nodesStructure.nodeDataBaseGroup={
					'id':'',
					'name':'',
					'industries':[]
			}
			nodesStructure.nodeDataBaseIndustry={
					'id':'',
					'name':'',
					'subIdustries':[]
			}
			nodesStructure.nodeDataBaseSubIndustry={
					'id':'',
					'name':''
			}
			nodesStructure.nodeDataBaseCurrency={
					'id':'',
					'name':''
			}
			nodesStructure.nodeDataBaseOffice={
					'id':'',
					'officeName':''
			}
			nodesStructure.nodeDataBaseForex={
					'id':'',
					'currency':{},
					'date':'',
					'rates':[]
			}
			nodesStructure.nodeDataBaseRate={
					'id':'',
					'currency':{},
					'rate':''
			}
			nodesStructure.nodeDataBaseRegion={
					'id':'',
					'name':'',
					'subRegions':[]
			}
			nodesStructure.nodeDataBaseCountry={
					'id':'',
					'name':'',
					'offices':[]
			}
			nodesStructure.nodeDataBaseSubRegion={
					'id':'',
					'name':'',
					'countries':[]
			}
			nodesStructure.nodeDataBaseInvestementType={
					'id':'',
					'code':'',
					'description':'',
					'sign' : '',
					'instrument' : ''
			}
			nodesStructure.nodeDataBaseFinancialType={
					'id':'',
					'value':'',
					'reduced':''
			}
			nodesStructure.nodeDataBaseOrderedParameter={
					'id':'',
					'value':'',
					'rank':'',
					'delete':removable,
					//'editable': false,
					'Status' : false,
			}
			/*** Nodes will be pushed to the local data model ==> $scope.data ***/
			nodesStructure.n = {
					'title' : '',
					'index':'',
					'delete':removable,
					'editable':editable,
					'codeParent':'',
					'Status' : false,
					'addable':addable,
					'nodes' : []
				}
			nodesStructure.checkNode = {
					'title' : '',
					'checkBox':true,
					'editable': false,
					'etat':false,
					'checkable': editable,
					'nodes' : []
				}
			
			nodesStructure.date = {
					'title' : '',
					'index':'',
					'delete':removable,
					'codeParent':'forex',
					'editable':false,
					'currency':{},
					'Status' : false,
					'addable':addable,
					'nodes':[]
				}
			nodesStructure.rateForex={
					'title':'',
					'codeParent':'',
					'popup':true,
					'delete':false,
					'editable':false,
					'editableRate':editable,
					'Status' : false,
					'addable':addable,
					'nodes': []
			}
			nodesStructure.nodeReferenceCurrency={
					'id':'',
					'name':''
			}
			nodesStructure.parentNode={
					'title': '',
					'level': '',
					'index':'',
					'delete':removable,
					'editable':editable,
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.region={
					'title': '',
					'level': '',
					'delete':removable,
					'editable':editable,
					'index':'',
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.subRegion={
					'title': '',
					'level': '',
					'delete':removable,
					'editable':editable,
					'index':'',
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.sector={
					'title': '',
					'level': '',
					'delete':removable,
					'editable':editable,
					'index':'',
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.group={
					'title': '',
					'level': '',
					'delete':removable,
					'editable':editable,
					'index':'',
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.industry={
					'title': '',
					'level': '',
					'delete':removable,
					'editable':editable,
					'index':'',
					'Status' : false,
					'addable':addable,
					'role':'parent',
					'model':$rootScope.tab = [],
					'nodes': []}
			nodesStructure.financialType = {
					'title' : '',
					'index':'',
					'delete':removable,
					'editable':editable,
					'codeParent':'',
					'Status' : false,
					'addable':addable,
					'nodes' : []
				}
//			nodesStructure.hotDeal = {
//					'title' : '',
//					'index':'',
//					'delete':removable,
//					'editable':editable,
//					'codeParent':'',
//					'Status' : false,
//					'addable':addable,
//					'nodes' : []
//				}
//			nodesStructure.datevar = {
//					'title' : '',
//					'index':'',
//					'delete':removable,
//					'editable':editable,
//					'codeParent':'',
//					'Status' : false,
//					'nodes' : []
//				}
			return nodesStructure;
		}
	}
}]);
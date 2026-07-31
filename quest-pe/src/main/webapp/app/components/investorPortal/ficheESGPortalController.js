app.controller('ficheESGPortalController',function($scope,$window,$document,CompanyAndDeals,NotificationMsg,$location){
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	$scope.dealId = getDealId(); 
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 79 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 79 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	

	/************Initializations***************/	
	var  ficheESGFactory = new CompanyAndDeals();
	
	$scope.ficheESG = {aps : {}, enhancements : [], visitHistory : [], riskRatings : [], certifications : [], incidents : []};
	$scope.ficheESGParam ={};
	ficheESGFactory.getFicheESGParam($scope.dealId).then(function(data){
		$scope.ficheESGParam = data;
		if($scope.dealId){
			ficheESGFactory.getFicheESG($scope.dealId).then(function(data){
				$scope.ficheESG = data;
				$scope.loaderPage = false ; 
			})
		}
	})
	
	/********************************************************************************************************************************************/
	/**********************************************************		 grid defs 		************************************************************/
	/********************************************************************************************************************************************/
	
	
	/******ESG Visits History****/
	$scope.visitHistoryColumnDefs=[
	{
		field : 'date',
		type: 'date',
		cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Date',
	},
	{
		field : 'visitQues',
		headerCellLabel :'Visit/Questionnaire',
	},
	{
		field : 'dueDilMon',
		headerCellLabel :'Due Diligence / Monitoring',
		cellTemplate : '<span class="cell-height">'+
			           '{{grid.appScope.DueDilMon(row.entity[col.field])}}'+
                       '</span>',
        columnFunctions :	{
        	DueDilMon : function(item){
        		if(item == "Due_Diligence")
        			item = "Due Diligence";
        		return item;
        	}
        }	
	},
	];
	
	$scope.visitHistoryOptions= {
			add : function () {
			},
			title : "visits history",
	}
	
	
	/******	ENHANCEMENTS/IMPROVEMENTS 	****/
	$scope.enhancementsColumnDefs = [
	{
		field : 'type.value',
		headerCellLabel :'Enhancement ',
	},
	{
		field : 'startDate',
		type: 'date',
		cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Start date',
	},
	{
		field : 'description',
		headerCellLabel :'Description ',
	},
	{
		field : 'completetionDate',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',
		headerCellLabel :'Completetion date',
	}
	];
	
	$scope.enhancementsOptions= {
			add : function () {
			},
			title: "enhancement/improvements",
	}
	
	
	/********		Risk Rating		***********/
	$scope.riskRatingsColumnDefs= [
	{
		field : 'name',
		headerCellLabel :'Name',
	},
	{
		field : 'entryLevel.value',
		headerCellLabel :'Level at entry',
	},
	{
		field : 'currExitLevel.value',
		headerCellLabel :'Current/exit level'
	}
	];
	
	$scope.riskRatingsOptions= {
			add : function () {
			},
			title:"risk rating",
	}
	
	$scope.certificationsColumnDefs=[
	{
		field : 'name',
		headerCellLabel :'Name',
	},
	{
		field : 'affiliate.name.name',
		headerCellLabel :'Affiliate'
	},
	{
		field : 'year',
		headerCellLabel :'Year',
	}
	];
	
	$scope.certificationsOptions= {
			add : function () {
			},
			title : "certifications", 
	}
	
	$scope.incidentsColumnDefs = [
	{
		field : 'date',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy hh:mm a \'',
		headerCellLabel :'Date and Time of incident',
	},
	{
		field : 'type.value',
		headerCellLabel :'Type of incident',
		minWidth: '80',
	},
	{
		field : 'severity.value',
		headerCellLabel :'Severity of incident',
		minWidth: '120',
		
	},
	{
		field : 'personEnvolved',
		headerCellLabel :'Name of person/ Involved/injured/decreased ',
		minWidth: '150',
	},
	{
		field : 'contextualInfos',
		headerCellLabel :'Narrative and contextual information ',
		minWidth: '150',
	},
	{
		field : 'workRelated',
		headerCellLabel :'Whether the incident was work or non-work related',
		minWidth: '150',
	},
	{
		field : 'cause',
		headerCellLabel :'Cause of the incident',
		minWidth: '120',
	},
	{
		field : 'actionsTaken',
		headerCellLabel :'Actions Taken',
		minWidth: '120',
	},
	]
	
	$scope.incidentsOptions= {
			add : function () {
			},
			scrollable:true,
			title: "incidents/accidents ", 
	}
	
})
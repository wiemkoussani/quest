app.controller('dealContactsController',function($scope,$uibModal,$timeout, Company,$location,$timeout,RedirectionFactory,Deal,NotificationMsg){
	
	/***	initialize 	***/
	var companyFactory = new Company() ; 
	var dealStatusEnum={
			IDENTIFIED : "Identified", 
			SCREENING_COMMITTEE : "Screening committee",
			TERM_SHEET:"Term sheet",
			DUE_DILIGENCE:"Due diligence",
			SIGNING : "Signing",
			IN_PORTFOLIO:"In portfolio",
			EXITED :"Exited", 
			ON_HOLD:"On hold",
			DEAD:"Dead"
	} ; 
	
	var dealEnum = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","IN_PORTFOLIO","EXITED","ON_HOLD","DEAD"]
	var getDealId = function(){
		var params = $location.search();
		if(params && params.id){
			return Number(params.id);
		}
		return null;
	};
	
	$scope.dealId = getDealId(); 
	$scope.itemPerPage = 20;
	var dealFactory = new Deal()
	dealFactory.getCompanyName($scope.dealId).then(function(data){
		$scope.company = data;
		$scope.companyId = data.id ; 
	})

	/***	get grid data ***/
	
	
	$scope.showGrid = false ;  
	$scope.getContactByPage = function(page){
		$scope.showGrid = false ;
		$scope.loaderPage = true ; 
		if($scope.dealId){
			companyFactory.getContactList(Number($scope.dealId),page,$scope.itemPerPage).then(function(data){
				$scope.data = [];
				angular.forEach(data.results, function(item){
					var modifiedContact = item;
					if(dealEnum.indexOf(modifiedContact.type) >-1){
						modifiedContact.type = dealStatusEnum[modifiedContact.type];
					}
					$scope.data.push(modifiedContact) ;
				})
				$scope.paginationOptions={
					totalItems : data.count,
					getPage:function(newPage,pageSize){
						$scope.getContactByPage(newPage) 
					},
					itemsPerPage : $scope.itemPerPage,
				}
				
				$scope.showGrid = true ;
				$scope.loaderPage = false ; 
				
			}) 
		}
	} 
	
	$scope.getContactByPage(1) ;
		
	
	/***	initialize grid	Contacts ***/
	$scope.contactsGridOption = {
		edit : function(entity){
			RedirectionFactory.redirectFromDealContactsToContactDetailsPage(entity.id, $scope.dealId) ;
		},
		add: function () {
			$scope.addContact();
		},
		scrollable:true,
		title:"contacts",
		content: "contact",
		withFixedHeader: true
	}
	
	$scope.columnDefs = [
	{
		field: 'firstName',
	    headerCellLabel : 'First name',
	    type : 'string',
	    minWidth:'140'	
	},
	{
		field: 'lastName',
	    headerCellLabel : 'Last name',
	    type : 'string',
	    minWidth:'140'
	},
	{
		field: 'employee.name',
		displayName:'Company',
		headerCellLabel : 'Company',
		type: 'string',
		minWidth:'140'
	},
	{
		field: 'type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    minWidth:'120'
	},
	{
		field: 'jobTitle',
	    headerCellLabel : 'Job title',
	    type : 'string',
	    minWidth:'120'
	},
	{
		field: 'email',
	    headerCellLabel : 'Email',
	    type : 'string',
	    minWidth:'140'
	},
	{
		field: 'phone',
		headerCellLabel : 'Phone',
	    type : 'string',
	    minWidth:'120'
	},
	{
		field: 'contactOwner.name', 
		displayName:'Contact owner',
	    headerCellLabel : 'Contact owner',
	    type : 'string',
	    minWidth:'150'
	},
	];
	

	
	/***	add contact		****/
	$scope.addContact = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	company : function(){
	        		return $scope.company;
		        }
		}
	    });
		modalInstance.result.then(function(result){
			if(result){
				$scope.getContactByPage(1) ;
				NotificationMsg.successMsg('Success','Contact was successfully saved');
			}
		})
	}
});
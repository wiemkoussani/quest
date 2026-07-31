app.controller("profileAllContactsController",function($scope,$uibModal,Investor,NotificationMsg,RedirectionFactory){
	
	var investorFactory = new Investor();
	$scope.itemsPerPage = 20;
	investorFactory.getInvestor($scope.investorId).then(function(data){
		$scope.investor = data;
	})
	
	$scope.columnDefs = [
	{
		field: 'firstName',
	    headerCellLabel : 'First Name',
	    type : 'string',
	    minWidth:'140'
	},
	{
		field: 'lastName',
	    headerCellLabel : 'Last Name',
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
	    minWidth:'140'
	},
	{
		field: 'jobTitle',
	    headerCellLabel : 'Job title',
	    type : 'string',
	    minWidth:'140'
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
	    minWidth:'140'
	},
	{
		field: 'contactOwner.name', 
		displayName:'Contact owner',
	    headerCellLabel : 'Contact owner',
	    type : 'string',
	    minWidth:'140'
	},
	];
	
	$scope.showGrid=false;
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		investorFactory.getContactsByInvestorId($scope.investorId,page,itemsPerPage).then(function(data){
			$scope.data = data.results ;
			
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
					},
					itemsPerPage : itemsPerPage
			}
			 
			$scope.loaderPage = false ;
			$scope.showGrid=true ;
		})
	}
	
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
	
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectFromInvestorContactsToContactDetails(entity.id,$scope.investorId);
			},
			add : function(){
			},
			scrollable:true,
			title:"contacts",
			content:"contact"
	};
	
	/***	add contact		****/
	$scope.addContact = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addSummarizedContactController',
	        resolve : {
	        	investor : function(){
	        		return $scope.investor;
		        }
	        }
	    });
		modalInstance.result.then(function(result){
			if(result){
				$scope.refreshGrid(1,$scope.itemsPerPage) ;
				NotificationMsg.successMsg('Success','Contact saved successfully saved');
			}
		})
	}
})
app.controller('portfolioCompaniesController',function($scope,$uibModal,$window,Contact,$timeout,NotificationMsg,AfricinvestEntity){
	
	/**	initialization	**/
	$scope.showLastLevelCountry=false;
	var contactFactory = new Contact();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	$scope.itemsPerPage = 20;
	$scope.showGrid=false ;
	$scope.filterElement = false;
	$scope.hasAddContactPermission = false;
	$scope.hasAddActivityPermission = false;
	$scope.hasAddCompanyPermission = false;
	$scope.hasRemoveContactPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addContact"){
			$scope.hasAddContactPermission=true;
		}
		if($scope.roles[i]=="addActivity"){
			$scope.hasAddActivityPermission=true;
		}
		if($scope.roles[i]=="addCompany"){
			$scope.hasAddCompanyPermission=true;
		}
		if($scope.roles[i]=="removeContact"){
			$scope.hasRemoveContactPermission=true;
		}
	}
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.filter = {
			firstName : '',
			lastName : '',
			employedBy : [],
			types : [],
			locations : [],
			relatedTo : []
	}
	
	$scope.initialFilter = {
			firstName : '',
			lastName : '',
			employedBy : [],
			types : [],
			locations : [],
			relatedTo : []
	}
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
	$scope.columnDefs = [
	{
		field: 'firstName',
	    headerCellLabel : 'First Name',
	    type : 'string',
	    minWidth:"120"	
	},
	{
		field: 'lastName',
	    headerCellLabel : 'Last Name',
	    type : 'string',
		minWidth:"120"

	},
	{
		field: 'employee.name',
		displayName:'Company',
	    headerCellLabel : 'Company',
	    type: 'string',
	    minWidth:"180"
	},
	{
		field: 'type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    minWidth:"120",
	    cellTemplate : '<span class="cell-height info-item">'+
		   '{{grid.appScope.displayType(row.entity[col.field])}}'+
		   '</span>',
	        columnFunctions :	{
	        	displayType : $scope.displayType
	        }
	},
	{
		field: 'jobTitle',
	    headerCellLabel : 'Job title',
	    type : 'string',
	    minWidth:"120"
	},
	{
		field: 'email',
	    headerCellLabel : 'Email',
	    type : 'string',
	    minWidth:"150"
	},
	{
		field: 'phone',
	    headerCellLabel : 'Phone',
	    type : 'string',
	    minWidth:"130",
	},
	{
		field: 'contactOwner.name', 
		displayName:'Contact owner',
	    headerCellLabel : 'Contact owner',
	    type : 'string',
	    minWidth:"140"
	},
	];
	
 	$scope.options = { 
 			edit : function(entity){
 				if($scope.hasAddContactPermission){
 					var link = "crmIndex.html#/contactDetails?id="+entity.id;
 					$window.open(link);
     			}else{
     				var message="Sorry you do not have permission to edit contacts";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertContactList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertContactListController',
	    				resolve :{
	    					message:function(){
	    						return message;
	    					},
	    					popupType: function(){
	    						return popupType;
	    					},
	    				}
	    			});
     			}
 			},
 			add : function(){
 				var link = "crmIndex.html#/addContact";
     			location.href = link;
     		},
     		remove : function(row){
     			contactFactory.verifieContactExistence(row.id).then(function(data){
				if(!data.exist){
	    			if($scope.hasRemoveContactPermission){
	    				var message="Do you really want to delete this contact ?";
						var popupType = popupTypesEnum.CONFIRMATION;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertContactList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertContactListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
		    			modalInstance.result.then(function(){
		    				contactFactory.removeContact(row.id).then(function(data){
		    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage) ;
		    				})
		    			})
					}else{
						var message="Sorry you do not have permission to delete contacts";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertContactList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertContactListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
					}
					}else{
						var message="This contact can not be deleted!";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertContactList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertContactListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
					}
    			})
    		},
     		scrollable:true,
     		title :"portfolio Companies",
     		content : "portfolio Company",
			withFixedHeader: true,
 	};
	
 	
 	$scope.refreshGrid = function(page,itemsPerPage){
 		$scope.loaderPage = true ;
 		contactFactory.getPortfolioCompaniesByPage(page,itemsPerPage).then(function(data){
			
 			$scope.data = [];
			angular.forEach(data.results, function(item){
				var modifiedContact = item;
				if(dealEnum.indexOf(modifiedContact.type) >-1){
					modifiedContact.type = dealStatusEnum[modifiedContact.type];
				}
				$scope.data.push(modifiedContact) ;
			})

			$scope.paginationOptions = {
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) ;
					},
					itemsPerPage : itemsPerPage
			};
			
			$scope.loaderPage = false ;	                 	
			$scope.showGrid=true ;
			
		},function(error){
			console.log(error);
		});
 	}
 	$scope.refreshGrid(1,$scope.itemsPerPage);
 	
	/** Modal Add Company **/
	$scope.addCompany = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				NotificationMsg.successMsg('Success','The company was successfully saved');
			}
		})
    }
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	immediatelySaveActivity: function(){
		        	return true;
		        },
		        activity : function(){
		        	return activity;
		        },
		        contact : function(){
		        	return null;
		        }
	        },
	        controller : 'addActivityController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				NotificationMsg.successMsg('Success','The activity was successfully saved');
			}
		})
    }
	
	/***************	FILTER FUNCTION 	********************/
	/***	initialize filter with parameter	***/
	contactFactory.getContactFilterParmaeters().then(function(data){
		$scope.contactParam = data;
		for(var i=0;i<$scope.contactParam.types.length;i++){
			if($scope.contactParam.types[i].value   == "IN_PORTFOLIO"){
				$scope.initialFilter.types.push($scope.contactParam.types[i]) ;
				$scope.filter.types.push($scope.contactParam.types[i]);
			}
		}
	});
	$scope.getContactParameters = function(){
		$scope.filterElement = !$scope.filterElement  ;
	}
	
	
	/***	refresh employed by list in filter	****/
	$scope.employedByParameters = [] ;
	
	$scope.refreshEmployedByParameters = function(word){
		$scope.employedByParameters = [];
		if(word){
			$scope.employedByLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.employedByParameters= data ;
				$timeout(function(){					
					$scope.employedByLoader = false ;
				},1500)
			})
		}
	}
	/***	refresh related to in filter ***/
	$scope.relatedToParameters= [] ;
	$scope.refreshRelatedToParameters = function(word){
		$scope.relatedToParameters = [];
		if(word){
			$scope.relatedToLoader = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds(word).then(function(data){
				$scope.relatedToParameters = data ;
				$timeout(function(){					
					$scope.relatedToLoader = false ;
				},1500)
			})
		}
	}
	
	$scope.filterResult = function(){
		$scope.initialFilter.firstName = $scope.filter.firstName;
		$scope.initialFilter.lastName = $scope.filter.lastName;
		$scope.initialFilter.employedBy = $scope.filter.employedBy;
		$scope.initialFilter.relatedTo = $scope.filter.relatedTo;
		$scope.initialFilter.locations = $scope.filter.locations;
		
		$scope.showGrid=false ;
		$scope.loaderPage = true ;
		
		contactFactory.getFilteredContacts($scope.initialFilter,1).then(function(data){
				
			$scope.data = data.results ;
				
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						contactFactory.getFilteredContacts($scope.initialFilter,newPage).then(function(pageData){
							$scope.data = pageData.results ;
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : 20
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;		
		});
	}
	
	$scope.resetFilter = function(){
		$scope.filter.firstName = '';
		$scope.filter.lastName = '';
		$scope.filter.employedBy = [];
		$scope.filter.relatedTo = [];
		$scope.filter.locations = [];
	}
})
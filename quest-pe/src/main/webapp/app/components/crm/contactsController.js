app.controller('contactsController',function($scope,$window,$rootScope,$uibModal,Contact,$timeout,NotificationMsg,AfricinvestEntity,uiUploader,ROOT){
	
	/***	initialization	***/
	var contactFactory = new Contact();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	$scope.itemsPerPage = 20;
	$scope.showGrid=false ;
	$scope.showLastLevelCountry=false;
	$scope.loaderPage = true ;
	$scope.filterElement = false;
	$scope.currentPage = 1;
	$scope.isDataFiltered = false;
	$scope.letter = "A";
	
	$scope.hasAddContactPermission = false;
	$scope.hasAddActivityPermission = false;
	$scope.hasAddCompanyPermission = false;
	$scope.hasExportContactPermission = false;
	$scope.hasImportContactPermission = false;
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
		if($scope.roles[i]=="exportContactsToExcel"){
			$scope.hasExportContactPermission=true;
		}
		if($scope.roles[i]=="importContactsFromExcel"){
			$scope.hasImportContactPermission=true;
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
			employedBy : [],
			types : [],
			locations : [],
			relatedTo : []
	}
	
	$scope.initialFilter = {
			firstName : '',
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
	
	var dealEnum = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","ON_HOLD","DEAD"];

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
     		title:"contacts",
     		content:"contact",
			withFixedHeader: true

     };
	
	$scope.columnDefs = [
	{
		field: 'firstName',
	    headerCellLabel : 'First Name',
	    type : 'string',
	    width:'12%'
	},
	{
		field: 'lastName',
	    headerCellLabel : 'Last Name',
	    type : 'string',
	    width:'12%'
	},
	{
		field: 'employee.name',
		displayName:'Company',
	    headerCellLabel : 'Company',
	    type: 'string',
	    width:'9%'
	},
	{	
		field: 'type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    width:'8%'
	},
	{
		field: 'jobTitle',
	    headerCellLabel : 'Job title',
	    type : 'string',
	    width:'10%'
	},
	{
		field: 'email',
	    headerCellLabel : 'Email',
	    type : 'string',
	    width:'12%'
	},
	{
		field: 'phone',
	    headerCellLabel : 'Phone',
	    type : 'string',
	    width:'10%'
	},
	{
		field: 'contactOwner.name', 
		displayName:'Contact owner',
	    headerCellLabel : 'Contact owner',
	    type : 'string',
	    width:'15%'
	},
	];
	
	
	
	
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.isDataFiltered = false;
		$scope.loaderPage = true ;
		contactFactory.getContactsByPage(page,itemsPerPage).then(function(data){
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
						$scope.currentPage = newPage;
						$scope.refreshGrid(newPage, $scope.paginationOptions.itemsPerPage);
					},
					itemsPerPage : itemsPerPage
			}
			$scope.loaderPage = false ;
			$scope.showGrid=true ;
		});
	}
	
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
	
	
	$scope.showGrid=false ;
	$scope.getContactByFirstLetter = function(page,itemsPerPage,letter){
		$scope.isDataFiltered = true;
		$scope.loaderPage = true ;
		$scope.letter = letter;
		contactFactory.getContactByFirstLetter(page,itemsPerPage,letter).then(function(data){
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
						$scope.currentPage = newPage;
						$scope.getContactByFirstLetter(newPage, $scope.paginationOptions.itemsPerPage,letter);
					},
					itemsPerPage : itemsPerPage
			}
			$scope.loaderPage = false ;
			$scope.showGrid=true ;
		});
	}
	
	/** Fn to show the type of ui shown **/
	$scope.minatureTable = false;
	$scope.showGridOrMinature = function (uiType) {
		if (uiType === 'minature') {
			$scope.uiTypeShown = true;
		}else {
			$scope.uiTypeShown = false;
		}
	}
	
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
		        	var activityCone = angular.copy(activity);
		        	return activityCone ;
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
	
	/***************	FILTER    FUNCTIONS	 *************/
	/***	initialize filter with parameter	***/
	contactFactory.getContactFilterParmaeters().then(function(data){
		$scope.contactParam = data;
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
				},1500);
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
				},1500);
			})
		}
	}
	
	$scope.showGrid=false ;
	$scope.filterResult = function(itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.initialFilter.firstName = $scope.filter.firstName;
		$scope.initialFilter.lastName = $scope.filter.lastName;
		$scope.initialFilter.types = $scope.filter.types;
		$scope.initialFilter.employedBy = $scope.filter.employedBy;
		$scope.initialFilter.relatedTo = $scope.filter.relatedTo;
		$scope.initialFilter.locations = $scope.filter.locations;
		$scope.loaderPage = true ;
		contactFactory.getFilteredContacts($scope.initialFilter,1,itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						contactFactory.getFilteredContacts($scope.initialFilter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
							$scope.data = pageData.results ;
							
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : itemsPerPage
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
				
		});
	}
	
	$scope.resetFilter = function(){
		$scope.filter = {
				'firstName' : '',
				'lastName' : '',
				'employedBy' : [],
				'types' : [],
				'locations' : [],
				'relatedTo' : []
		}
	}
	/**************************************		File uploading 	***********************************************/
	 $scope.filesToUpload = [];
	 $scope.uploadedFile = undefined ; 
	 
	 $scope.uploadFiles = function() {
	        uiUploader.startUpload({
	            url: ROOT+'rest/erp/contacts/sendFileToImportService',
	            concurrency: 2,
	            onProgress: function(file) {
	                $scope.$apply();
	            },
	            onCompleted: function(file, response) {
//	                if(!$scope.company.documents)
//	                	$scope.company.documents=[];
//	                file.documentDto = JSON.parse(response);
//	                $scope.company.documents.push(JSON.parse(response));
//	            	$scope.uploadedFile = JSON.parse(response);
//	            	console.log($scope.uploadedFile) ;
	                $scope.filesToUpload = [];
	                uiUploader.files=[];
	                uiUploader.removeFile(file);
	                $scope.$apply();
	                
	            }
	        });
	    };

	    /*** to select files tp upload	****/
	    $timeout(function(){    	
	    	var element = document.getElementById('file');
	    	element.addEventListener('change', function(e) {
	    		var files = e.target.files;
	    		uiUploader.addFiles(files);
	    		$scope.filesToUpload = uiUploader.getFiles();
	    		$scope.$apply();
	    	});
	    });
	    
	    
	    /***	remove from uploader	***/
	    $scope.removeFromUploader = function(file) {
	        uiUploader.removeFile(file);
	    };
	    
	    $scope.requestPage = function (dirPage) {
	    	$scope.$broadcast('paginate',dirPage);
	    }
	    
	    /***	add Contacts From CSV file	***/
	    $scope.addContactsFromCSVfile=function(){

//	    	$scope.uploadedFile = undefined ; 
//	    	$scope.filesToUpload = [];
	    	if($scope.uploadedFile){
	    		contactFactory.addContactsFromCSVFile($scope.uploadedFile.id).then(function(data){
	    		})
	    	}
	    }
	    
	    $scope.exportData = function(){
	    	$scope.loaderPage = true ;
	    	if($scope.isDataFiltered){
	    		contactFactory.exportFilteredContacts($scope.initialFilter).then(function(data){
	    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
	    			window.location.href = url;
	    			$scope.loaderPage = false ;
	    		})
	    	}else{
	    		contactFactory.exportAllContacts().then(function(data){
	    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
	    			window.location.href = url;
	    			$scope.loaderPage = false ;
	    		})
	    	}
	    }
})
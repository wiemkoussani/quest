app.controller('addContactController',function($scope,$uibModal,$window,$document,uibDateParser,Investor,Contact,$timeout, NotificationMsg,$rootScope,$location,RedirectionFactory,AfricinvestEntity){
	$scope.showLastLevelCountry=true;
	var getCompanyId = function(){
		var params = $location.search();
		if(params && params.companyId){
			return Number(params.companyId);
		}
		return null;
	};
	
	$scope.addActivities = false;
	$scope.addCompanies = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addActivity"){
			$scope.addActivities=true;
		}
		if($scope.roles[i]=="addCompany"){
			$scope.addCompanies=true;
		}
	}
	
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
		    placeholderText: '',
	}
	
	$scope.reputationFroalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
		    placeholderText: '',
		    events : {
		        'froalaEditor.initialized' : function(e, editor) {
		        	 $scope.$watch("contact.haveReputationIssues",function(){
		        		 if(!$scope.contact.haveReputationIssues){
		        			 editor.edit.off();
		        		 }else{
		        			 editor.edit.on()
		        		 }
		        	    },true);
		        }
		      }
	}

	$scope.companyId = getCompanyId() ;  
	$scope.isPristine = true;
	
	var getDealId = function(){
		var params = $location.search();
		if(params && params.dealId){
			return Number(params.dealId);
		}
		return null;
	};
	$scope.dealId = getDealId();
	
	var getInvestorId = function(){
		var params = $location.search();
		if(params && params.investorId){
			return Number(params.investorId);
		}
		return null;
	};
	$scope.investorId = getInvestorId();
	
	/**	Stop key propagation **/
	function stopRKey(evt) { 
		var evt = (evt) ? evt : ((event) ? event : null); 
		var node = (evt.target) ? evt.target : ((evt.srcElement) ? evt.srcElement : null); 
		if ((evt.keyCode == 13) && (node.nodeName=="INPUT")) 
			return false; 
	 }; 
	document.onkeypress = stopRKey;
	
	
	/**	Initialization **/
	$scope.editCoordinationMail = false;
	$scope.editCoordinationPhone = false ;
	
	$scope.contact={
			status : undefined,
			importance : undefined,
			firstName:undefined,
			lastName : undefined,
			type:undefined,
			introducedDate : (new Date()).setHours(0,0,0,0),
			mails:[],phones:[],
			countries:[],
			introducers : [],
			contactOwner : undefined,
			howDoWeMeet : undefined,
			activities : [],
			relations : [],
	};
	
	
	$scope.input= {mail :undefined ,phone :undefined, countries : []};
	
	$scope.mailAlreadyExists = false;
	
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	var contactFactory = new Contact();
	
	var investorFactory = new Investor();
	
	/***	function to initialize		****/
	$scope.refresh = function(){
		$scope.loaderPage = true;
		contactFactory.getParameters().then(function(data){
			
			$scope.contactParameter = data;
			
			//initialize company
			if($scope.companyId){
				africinvestEntityFactory.getAfricinvestEntity($scope.companyId).then(function(data){
					$scope.employedByParameters.push(data) ;
					$scope.contact.employedBy = data ;
				})
			}
			
			//initialize employedBy
			if($scope.investorId){
				investorFactory.getInvestor($scope.investorId).then(function(data){
					$scope.contact.employedBy = data ;
					$scope.contact.employedBy.name = data.institutionName;
				})
			}
			
			// initialize contact status
			for(var i=0;i<$scope.contactParameter.status.length;i++ ){
				if($scope.contactParameter.status[i].value.toLowerCase()=='active'){
					$scope.contact.status=$scope.contactParameter.status[i];
					break;
				}
			}
			// initialize contact importance
			for(var i = 0;i<$scope.contactParameter.importances.length;i++){
				if($scope.contactParameter.importances[i].value.toLowerCase()=="medium"){
					$scope.contact.importance=$scope.contactParameter.importances[i];
					break;
				}
			}
			$scope.loaderPage = false;
		});
	}
	$scope.refresh();
	
	/*******	to accelerate  ui select behaviour in introducedBy / employed by /parent group / Contact Owner*****/
	$scope.introducedByParameters = [];
	$scope.refreshIntroducedByParameters = function(word){
		$scope.introducedByParameters = [];
		if(word){
			$scope.showIntroducedByLoader = true ;
			africinvestEntityFactory.getFoundContactsUsers(word).then(function(data){
				$scope.introducedByParameters = data ;
				$timeout(function(){
					$scope.showIntroducedByLoader = false ;
				},1500);
			})
		}
	}
	
	$scope.contactOwnerParameters = [] ; 
	$scope.refreshContactOwnerParameters = function(word){
		$scope.contactOwnerParameters = []
		if(word){
			$scope.showContactOwnerSpinner = true ;
			africinvestEntityFactory.getFoundContactsUsers(word).then(function(data){
				$scope.contactOwnerParameters = data ; 
				$timeout(function(){					
					$scope.showContactOwnerSpinner = false ;
				},700);
			})
		}
	}
	
	
	
	
	$scope.employedByParameters = [] ; 
	$scope.refreshEmployedBy = function(word){
		$scope.employedByParameters = [];
		if(word){
			$scope.showEmployedSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.employedByParameters= data ; 
				$timeout(function(){					
					$scope.showEmployedSpinner = false ;
				},700);
			})
		}
	}
	
	$scope.parentGroupParameters = [] ; 
	$scope.refreshParentGroup = function(word){
		$scope.parentGroupParameters  = [];
		if(word){
			$scope.showParentGroupSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.parentGroupParameters = data ; 
				$timeout(function(){					
					$scope.showParentGroupSpinner = false ;
				},700);
			})
		}
	}
	
	/*** add email to contact 	****/
	$scope.addMailToContact= function(keyCode){
		if(keyCode==13){
			if($scope.input.mail){
				contactFactory.testMailValidation($scope.input.mail).then(function(data){
					if(data['alreadyExists']==true){
						$scope.mailAlreadyExists=true;
					}else{
						if(!$scope.contactMails)
							$scope.contactMails=[]
						var contactMail={mainMail:null,mail:$scope.input.mail}
						var indx = $scope.contactMails.indexOf(contactMail.mail);
						if (indx > -1){
						  $scope.contactMails[indx] = contactMail.mail ;
						  $scope.editCoordinationMail = false ;
						} else if ($scope.editCoordinationMail == true){					
						  var indxMail = $scope.contactMails.indexOf($scope.coordinationToEdit);
						  $scope.contactMails[indxMail] = contactMail.mail ;
						  if ($scope.coordinationToEdit == $scope.contact.mainMail) {
							  $scope.contact.mainMail = contactMail.mail ;
						  }
						  $scope.editCoordinationMail = false ;
						}else {
							if($scope.contactMails.length == 0)
								$scope.contact.mainMail = contactMail.mail ; 

							$scope.contactMails.push(contactMail.mail);
						}
						
						$scope.input.mail= undefined;
					}
				})
			}
		}else if(keyCode==8){
			if($scope.mailAlreadyExists==true)
				$scope.mailAlreadyExists=false;
		}
	};

	/**	Add phone to contact**/
	$scope.addPhoneToContact=function(){
		if($scope.input.phone!='' && $scope.input.phone!=undefined){
			if(!$scope.contactPhones)
				$scope.contactPhones=[];
			
			if($scope.input.phone[0] !== '+')
				$scope.getCurrentPhone();				
				
			var contactPhone = {mainPhone:null, phone : $scope.input.phone};
			var indx = $scope.contactPhones.indexOf(contactPhone.phone);
			if (indx > -1){
			  $scope.contactPhones[indx].phone = contactPhone.phone ;	
			  $scope.editCoordinationPhone = false ;
			} else if ($scope.editCoordinationPhone == true){					
			  var indxPhone = $scope.contactPhones.indexOf($scope.coordinationToEdit);
			  $scope.contactPhones[indxPhone] = contactPhone.phone ;
			  
			  if ($scope.coordinationToEdit == $scope.contact.mainPhone) {
				  $scope.contact.mainPhone = contactPhone.phone ;
			  }
			  
			  $scope.editCoordinationPhone = false ;
			}else {
				if($scope.contactPhones.length==0)
					$scope.contact.mainPhone = contactPhone.phone ; 
				$scope.contactPhones.push(contactPhone.phone);
			}
			
			$scope.input.phone = undefined;
		}
	};
	
	/**	change Main Mail **/
	$scope.changeMainMail=function(mail){
		for(var i = 0;i<$scope.contactMails.length;i++){
			if($scope.contactMails[i]===mail)
				$scope.contact.mainMail= mail;
		}
	};
	
	/** Get value of the phone and format it using the pattern in placeholder **/
	$scope.getCurrentPhone = function (){
		$scope.newElm = angular.element("#phone");
		$scope.formatPhone($scope.newElm[0].placeholder,$scope.input.phone);
	}
	
	/** Convert phone  string **/
	$scope.formatPhone = function(pattern,tel){
		var arr = [];
		$scope.detectPos(pattern,arr);			
		$scope.input.phone = $scope.formatPhoneString($scope.input.phone,arr);
	};
	
	/** Convert phone to pattern of the string **/
	$scope.formatPhoneString = function (tel, arr) {
		var i = 0;
		var j = 0;
		var str = "";
		var pos= arr[0];
		tel = "+" + tel ;
		
		while ( i < tel.length ) {
			if (i == pos) {
				if(arr[j+1]) {
					pos = pos + arr[j+1];			   
				}
				str = str + " ";
				j++;
			}
			str = str + tel[i]; 	
			i++;
		}
		
		return str ;
	}
	
	/** return the positions spaces in string **/
	$scope.detectPos = function (str,array) {
	  var pos = str.indexOf(' ');

	  if (pos == -1) {
	    return array ;
	  }
	  
	  if (pos > -1 ) {
	    array.push(pos);
	    str = str.slice(pos+1, str.length);		
	    $scope.detectPos(str,array);
	  } 
    }
	
	/**	change Main Phone**/
	$scope.changeMainPhone= function(phone){
		for(var i = 0;i<$scope.contactPhones.length;i++){
			if($scope.contactPhones[i]===phone)
				$scope.contact.mainPhone=phone;
		}
	};
	
	/*** edit coordination to contact ***/
	$scope.editContactCoordination = function(toChangeIt,contactCoordination,idx){
		switch (toChangeIt) {
		    case "mail":
		    	$scope.input.mail = contactCoordination ;
		    	$scope.editCoordinationMail = true ;
		    	$scope.coordinationToEdit =  contactCoordination;
		        break;
		    case "phone":
		    	$scope.input.phone = contactCoordination ;
		    	$scope.editCoordinationPhone = true ;
		    	$scope.coordinationToEdit =  contactCoordination;
		    	break;
	    }
	}
	
	/*** remove coordination to contact ***/
	$scope.removeContactCoordination = function(toChangeIt,coordination){
	  switch (toChangeIt) {
	    case "mail":
	    	var idx = $scope.contactMails.indexOf(coordination);
	    	$scope.contactMails.splice(idx,1);
	    	
	    	if ($scope.contactMails.length === 1) {
    			$scope.contact.mainMail = $scope.contactMails[0] ;
	    	}
	    	
	    	if($scope.contactMails.length == 0) {
	    		$scope.contact.mainMail = null ;
	    	}
	    	
	    	break;
	    case "phone":
	    	var idx = $scope.contactPhones.indexOf(coordination);
	    	$scope.contactPhones.splice(idx,1);
	    	
	    	if ($scope.contactPhones.length === 1) {
    			$scope.contact.mainPhone = $scope.contactPhones[0] ;
	    	}
	    	
	    	break;
	  }
	}
	
	/** Function to filter main mail or main phone in array **/
	$scope.filterMainCoordination = function () {
		$scope.contact.mails = $scope.contactMails.filter(function (email) {
			if (email !== $scope.contact.mainMail){
				return email;
			}
		});
		
		if(!$scope.contactPhones)
			$scope.contactPhones = [];
		
		if ($scope.contactPhones.length > 0) {			
			$scope.contact.phones = $scope.contactPhones.filter(function (phone){
				if (phone !== $scope.contact.mainPhone){
					return phone;
				}
			});
		}else {
			$scope.contact.mainPhone = null;
		}
	}
	
	/**	save contact	**/
	$scope.save = function(){		
		$scope.filterMainCoordination ();
		contactFactory.save($scope.contact).then(function(data){
			if($scope.dealId){
				RedirectionFactory.redirectToDealContactsPage($scope.dealId) ; 
			}else if($scope.investorId){
				RedirectionFactory.redirectToInvestorContactsPage($scope.investorId) ; 
			}
			
			$scope.contact={firstName:undefined,lastName : undefined,type:undefined,introducedDate : (new Date()).setHours(0,0,0,0), mails:[],phones:[]};
			$scope.input= {mail :undefined ,phone :undefined};
			$rootScope.ShowSuccessNotification=true ; 
			
			var link = "crmIndex.html#/contactDetails?id="+data.id;
 			location.href = link;
		});
	};
	

	
	$scope.showGrid=true;
	
	$scope.cancel=function(){
		$scope.input= {mail :'' ,phone :''};
		$scope.mailAlreadyExists = false;
		$scope.contact={
				status : undefined,
				importance : undefined,
				firstName:undefined,
				lastName : undefined,
				type:undefined,
				introducedDate : (new Date()).setHours(0,0,0,0),
				mails:[],phones:[],
				countries:[],
				introducers : [],
				contactOwner : undefined,
				howDoWeMeet : undefined,
				activities : [],
				relations : [],
		};
		// initialize contact status
		for(var i=0;i<$scope.contactParameter.status.length;i++ ){
			if($scope.contactParameter.status[i].value.toLowerCase()=='active'){
				$scope.contact.status=$scope.contactParameter.status[i];
				break;
			}
		}
		// initialize contact importance
		for(var i = 0;i<$scope.contactParameter.importances.length;i++){
			if($scope.contactParameter.importances[i].value.toLowerCase()=="medium"){
				$scope.contact.importance=$scope.contactParameter.importances[i];
				break;
			}
		}
		// refresh grids
		$scope.showGrid=false;
		$timeout(function(){
			$scope.showGrid=true;
		})
	};
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity,toEdit,immediateSave) {
		if(!immediateSave)
			immediateSave=false;
		
		var modalInstance = $uibModal.open({
	        templateUrl: 'addActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	immediatelySaveActivity: function(){
		        	return immediateSave;
		        },
		        contact: function(){
		        	return null;
		        },
		        activity : function(){
		        	var activityCone = angular.copy(activity);
		        	return activityCone ;
		        }
	        },
	        controller : 'addActivityController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				if(immediateSave==true && toEdit== false){
					NotificationMsg.successMsg('Success','The activity was successfully saved');
				}else if(toEdit==true && immediateSave==false ){
					for(var i=0;i<$scope.contact.activities.length;i++){
						if($scope.contact.activities[i]===activity){
							$scope.contact.activities[i]=result;
							break;
						}
					}
				} else if(immediateSave==false ){
					if($scope.contact.activities==undefined)
						$scope.contact.activities=[];
					$scope.contact.activities.push(result);
				}
			}
		})
    };
    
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
	
	$scope.addCompanyAndRefreshEmployedBy = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	      });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.employedByParameters.push(addedCompany);
				$scope.parentGroupParameters.push(addedCompany);
				$scope.contact.employedBy= addedCompany;
			}
		})
    }
	
	$scope.addCompanyAndRefreshParentGroup= function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	    });
		modalInstance.result.then(function(result){
			if(result){
				var addedCompany = {id:result.id, name:result.name, type:"OTHER_COMPANY"};
				$scope.employedByParameters.push(addedCompany);
				$scope.parentGroupParameters.push(addedCompany);
				$scope.contact.parentGroup = addedCompany;
			}
		})
    }
    
	/**	add relation	**/
	$scope.addRelation = function(relation,toEdit) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addRelation.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addRelationController',
	        resolve : {
	        	relation: function(){
		        	var relationCone = angular.copy(relation);
		        	return relationCone;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			if(result){
				if(toEdit==true){
					for (var i=0;i<$scope.contact.relations.length;i++){
						if($scope.contact.relations[i]===relation){
							$scope.contact.relations[i]=result;
							break
						}
					}
				}else{
					if($scope.contact.relations==undefined)
						$scope.contact.relations=[];
					$scope.contact.relations.push(result);
				}
			}
		})
    };
    
  
  /*** 	Relation grid Initialization	 ****/
    
    $scope.roleOptions = {
    		edit : function(entity){
    			$scope.addRelation(entity,true);
    		},
    		add : function() {
    			$scope.addRelation();
    		},
    		scrollable:true,
    		getTotalItems : $scope.contact.relations.length,
    		title :"relations" ,
    		content :"relation" ,
    		withFixedHeaderSmall: true

    };
    
    /** Solution Temporaire  pagination add activities && add relation **/
    $scope.$watch("contact.relations",function(){
    	if($scope.contact.relations){
    	$scope.roleOptions.getTotalItems = $scope.contact.relations.length; 
    	}
    },true);
    
    $scope.$watch("contact.activities",function(){
    	if($scope.contact.activities){
    	$scope.activityOptions.getTotalItems = $scope.contact.activities.length;
    	}
    },true);
    /****************************/
    
    $scope.relationsColumnDefs = [
		{
			field : 'name.name',
			headerCellLabel :'Name',
			minWidth:'130'
		},
		{
			field : 'role.value',
			headerCellLabel :'Role',
			minWidth:'100'
		},
		{
			field : 'description',
			headerCellLabel :'Description',
			minWidth:'150',
	        cellFilter: 'htmlToPlaintext',
		},
	];
    
    
//    $scope.relationPaginationOptions={
//			itemsPerPage : 3
//	}
    
    /*** 	Activity grid Initialization	 ****/
    $scope.activityOptions = {
    		edit : function(entity){
    			$scope.addActivity(entity,true,false);
    		},
    		add : function(){
    			$scope.addActivity();
    		},
    		scrollable:true,
    		getTotalItems : $scope.contact.activities.length,
    		title: "activities",
    		content: "activity",
    		withFixedHeaderSmall: true

    }
    
    $scope.activitiesColumnDefs = [
    {
    	field: 'introducedDate',
    	type: 'date',
    	minWidth:'120',
    	cellFilter: 'date:\'dd/MM/yyyy\'',
    	headerCellLabel : 'Creation date',
    },    
    {
    	field: 'internalParticipants',
    	isMultiple: true,
    	type: 'object',
    	minWidth:'160',
    	cellClass:'multiple-col',
        headerCellLabel : 'Internal Participants',
        cellTemplate : '<div class="content-participant">'+
					   '<span class="{{col.field}} row-col">'+
					   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					   '{{grid.appScope.internalParticipants(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
					   '</span>'+
			           '</span></div>' +
			           '<div class="content-popover">'+
			           '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			           '<script type="text/ng-template" id="internalTpl.html">'+
			           '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
			           '</script>'+
			           '</div>',
        columnFunctions :	{
        	internalParticipants : function(participant){
        		if(participant)
	    			return participant.firstName + " " + participant.lastName;

        	}
        }		  
    },
    {
    	field: 'externalParticipants',
        isMultiple: true,
        type: 'object',
        minWidth:'160',
        cellClass:'multiple-col',
        headerCellLabel : 'External participants',
        cellTemplate : '<div class="content-participant">'+
					   '<span class="{{col.field}} row-col">'+
			           '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			           '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			           '</span>'+
			           '</span></div>'+
			           '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			           '<script type="text/ng-template" id="externalTpl.html">'+
			           '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{grid.appScope.externalParticipants(item)+"."}}</span>' +
			           '</script></div>',
        columnFunctions :	{
        	externalParticipants : function(participant){
        		if(participant)
        			return participant.firstName + " " + participant.lastName;

        	}
        }	
    },
    {
    	field: 'relatedTo',
        headerCellLabel : 'Related to',
        isMultiple: true,
        type: 'object',
        minWidth:'130',
        cellClass:'multiple-col',
        cellTemplate : '<div class="content-participant">'+
					   '<span class="{{col.field}} row-col">'+
					   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					   '{{grid.appScope.relatedTo(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
					   '</span>' +
					   '</span>'+
					   '</div>' + 
					   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'relatedToTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
					   '<script type="text/ng-template" id="relatedToTpl.html">'+
					   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
					   '</script></div>',
                columnFunctions :	{
                	relatedTo : function(relatedTo){
                		return relatedTo.name; 
                     }
                }	
    },
    {
    	field: 'type.value',
        headerCellLabel : 'Type',
        minWidth:'120'
    },
    {
    	field: 'subject',
    	headerCellLabel : 'Subject',
    	minWidth:'130'
    },
    {
    	field: 'notes',
        headerCellLabel : 'Notes',
        minWidth:'120',
        cellFilter: 'htmlToPlaintext',
    },                   
    ];
    
    
//	$scope.activityPaginationOptions={
//			itemsPerPage : 4
//	}
//	
	
	
    /****	Object inside accordion		***/
    $scope.actitivityControl = {addFunction: $scope.addActivity};	
	$scope.relationControl = {addFunction: $scope.addRelation} ;
	
	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	$scope.scrollToOffset = 65 ;
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 65 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
    /***********************************************************************************************************************************************************/


     
     /****************************************************************************************************************************************************************/
   
	$scope.changeKYCDescriptions=function(fild){
		if(fild=='PEP'){
			if($scope.contact.pep==false)
				$scope.contact.pepDescription = undefined;
		}else if(fild=='ReputationIssue'){
			if($scope.contact.haveReputationIssues==false)
				$scope.contact.issuesDescription = undefined;
		}
	 }
	
	/***	mails validation 	***/
	$scope.validateMails=function(){
		if($scope.contact.mainMail)
			return true ; 
		else 
			return false ;
	}
	/******************************************************************************************************************************************	
	 * **************************************************************************************************
	 * ***************************************************************************************************************************************/
	$scope.getTextEditor = function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'froalaTextEditor.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'froalaTextEditorController',
	        resolve : {
	        	text: function(){
		        	var textToEdit = angular.copy($scope.contact[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			if(field=='fatcaDescription'){
				$scope.isPristine=true;
			}else{
				$scope.isPristine=false;
				}
				$scope.contact[field] = result;
		})
	}
	
	/***	add Summarized Contact	***/
	$scope.addSummarizedContact=function(field){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addSummarizedContact.html',
	        backdrop : false,
	        windowClass: 'modal-1 sub-modal',
	        controller : 'addSummarizedContactController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				var contact = {
						id : result.id,
						name : result.firstName+" "+result.lastName,
						}
				if(field == "contactOwner"){
					$scope.contact.contactOwner = contact;
				}else if(field == "introducers"){
					$scope.contact.introducers.push(contact);
				}
			}
		})
	}

})
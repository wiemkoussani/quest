app.controller('contactDetailsController',function($scope,$uibModal,$window,$document,uibDateParser,Contact,$timeout, $location,$rootScope,NotificationMsg,RedirectionFactory,AfricinvestEntity,uiGridConstants,$filter){
	$scope.showLastLevelCountry=true;
	$scope.addEditContact = false;
	$scope.addActivities = false;
	$scope.addCompanies = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addContact"){
			$scope.addEditContact=true;
		}
		if($scope.roles[i]=="addActivity"){
			$scope.addActivities=true;
		}
		if($scope.roles[i]=="addCompany"){
			$scope.addCompanies=true;
		}
	}
	
	$scope.tab = 1;

    $scope.setTab = function (tabId) {
    	$scope.tab = tabId;
    };

    $scope.isSet = function (tabId) {
        return $scope.tab === tabId;
    };
	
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
	
	/**	Stop key propagation **/
	function stopRKey(evt) { 
		var evt = (evt) ? evt : ((event) ? event : null); 
		var node = (evt.target) ? evt.target : ((evt.srcElement) ? evt.srcElement : null); 
		if ((evt.keyCode == 13) && (node.nodeName=="INPUT")) 
			return false; 
	 }; 
	document.onkeypress = stopRKey;
	$scope.isPristine = true;
	
	/** Get Contact Url Params**/
	var getContactId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	var getInvestorId = function(){
		var params = $location.search();
		if(params && params.investorId){
			return Number(params.investorId);
		}
		return null;
	};
	$scope.investorId = getInvestorId();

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
	
	/***	get company id	***/
	var getDealId = function(){
		var params = $location.search();
		if(params && params.dealId){
			return Number(params.dealId);
		}
		return null;
	};
	$scope.dealId=getDealId() ; 
	

	/**	Initialization **/
	$scope.editCoordinationMail = false;
	$scope.editCoordinationPhone = false ;
	
	if($rootScope.ShowSuccessNotification==true){
		$timeout(function(){
			NotificationMsg.successMsg('Success','The contact was successfully saved');
			$rootScope.ShowSuccessNotification=false;
		},2000)
	}
	
	
	
	
	$scope.contact={
			status : undefined,
			importance : undefined,
			firstName:undefined,
			lastName : undefined,
			type:undefined,
			introducedDate : (new Date()).setHours(0,0,0,0),
			mails:[],phones:[],
			introducers : [],
			contactOwner : undefined,
			howDoWeMeet : undefined,
			activities : [],
			relations : [],
	};
	
	$scope.input= {mail :undefined ,phone :undefined};
	
	$scope.mailAlreadyExists = false;
	$scope.editCoordinationMail = false;
	$scope.editCoordinationPhone = false;
	
	var contactFactory = new Contact();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	
	/***	to get parameters	 ***/
	$scope.refresh = function(){		
		contactFactory.getParameters().then(function(data){
			$scope.contactParameter = data;
		});
	}
	$scope.refresh();
	
	/***	get contact	 ***/
	$scope.introducedByParameters = [];
	$scope.contactOwnerParameters = [] ;
	$scope.employedByParameters = [] ; 
	$scope.parentGroupParameters = [];
	
	$scope.loaderPage = true ; 
	contactFactory.getContact(Number(getContactId())).then(function(data){
		//initialize employed by and parent group parameters		
		$scope.employedByParameters.push(data.employedBy) ; 
		if(data.parentGroup)
			$scope.parentGroupParameters.push(data.parentGroup) ; 
		if(data.introducers && data.introducers.length){
			for(var i=0;i<data.introducers.length;i++){
				$scope.introducedByParameters.push(data.introducers[i]) ;
			}
		}
		if(data.contactOwner)
			$scope.contactOwnerParameters.push(data.contactOwner); 
		if(dealEnum.indexOf(data.type) >-1){
			data.type = dealStatusEnum[data.type];
		}
		$scope.contact = data;
		for(var i=0;i<data.activities.length;i++){
			for(var j=0;j<$scope.contact.activities[i].externalParticipants.length;j++){
				if($scope.contact.activities[i].externalParticipants[j].id==Number(getContactId()))
					$scope.contact.activities[i].externalParticipants[j].status='inactive';
			}
		}
		$scope.contactPhones = $scope.contact.phones ;
		$scope.contactMails = $scope.contact.mails;

		if ($scope.contact.mainMail) {
			$scope.contactMails.unshift($scope.contact.mainMail);
		}
		
		if ($scope.contact.mainPhone) {
			$scope.contactPhones.unshift($scope.contact.mainPhone);
		}		
		$scope.contact.fullName = $scope.contact.firstName +" "+$scope.contact.lastName;
		$scope.loaderPage = false ; 
	});
	
	/*******	to accelerate  ui select behaviour in introducedBy / employed by /parent group / Contact Owner*****/
		//***	refresh introduced By 	****
	$scope.refreshIntroducedByParameters = function(word){
		$scope.introducedByParameters =[];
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
	
		//***	refresh Contact Owner 	****
	$scope.refreshContactOwnerParameters = function(word){
		$scope.contactOwnerParameters = [];
		if(word){
			$scope.showContactOwnerSpinner = true;
			africinvestEntityFactory.getFoundContactsUsers(word).then(function(data){
				$scope.contactOwnerParameters = data ; 
				$timeout(function(){					
					$scope.showContactOwnerSpinner = false ;
				},700);
			})
		}
	}
		//***	refresh employed by 	****
	$scope.refreshEmployedBy = function(word){
		$scope.employedByParameters = [];
		if(word){
			$scope.showEmployedSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.employedByParameters= data ; 
				$scope.showEmployedSpinner = false ;
			})
		}
	}
	//***	refresh parent group	****
	$scope.refreshParentGroup = function(word){
		$scope.parentGroupParameters = [];
		if(word){
			$scope.showParentGroupSpinner = true;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
				$scope.parentGroupParameters = data ;
				$scope.showParentGroupSpinner = false;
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
	
	/**	change Main Phone**/
	$scope.changeMainPhone= function(phone){
		for(var i = 0;i<$scope.contactPhones.length;i++){
			if($scope.contactPhones[i]===phone)
				$scope.contact.mainPhone=phone;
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
	
	/*** edit coordination to contact ***/
	$scope.editContactCoordination = function(toChangeIt,contactCoordination,idx){
		switch (toChangeIt) {
		    case "mail":
		    	$scope.input.mail = contactCoordination ;
		    	$scope.editCoordinationMail = true ;
		    	$scope.coordinationToEdit =  contactCoordination
		        break;
		    case "phone":
		    	$scope.input.phone = contactCoordination ;
		    	$scope.editCoordinationPhone = true ;
		    	$scope.coordinationToEdit =  contactCoordination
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
		
		if ($scope.contactPhones.length > 0) {			
			$scope.contact.phones = $scope.contactPhones.filter(function (phone){
				if (phone !== $scope.contact.mainPhone){
					return phone;
				}
			});
		} else {
			$scope.contact.mainPhone = null;
		}
	}
	
	/**	save contact	**/
	$scope.save = function(){
		$scope.loaderPage = true ; 
		$scope.filterMainCoordination();
		contactFactory.save($scope.contact).then(function(data){
			contactFactory.getContact(Number(getContactId())).then(function(data){
				// case this view is added from deal contact
				if($scope.dealId){
					RedirectionFactory.redirectToDealContactsPage($scope.dealId)
				}else if($scope.investorId){
					RedirectionFactory.redirectToInvestorContactsPage($scope.investorId) ; 
				}

				$scope.contact = data;
				for(var i=0;i<data.activities.length;i++){
					for(var j=0;j<$scope.contact.activities[i].externalParticipants.length;j++){
						if($scope.contact.activities[i].externalParticipants[j].id==Number(getContactId()))
							$scope.contact.activities[i].externalParticipants[j].status='inactive';
					}
				}
				$scope.contact.fullName = $scope.contact.firstName +" "+$scope.contact.lastName;
				$scope.loaderPage = false ; 
				NotificationMsg.successMsg('Success','The contact was successfully saved');
				
			});
		});
	}
	
	$scope.showGrid=true
	/***	cancel 	***/
	$scope.cancel=function(){
		contactFactory.getContact(Number(getContactId())).then(function(data){
			$scope.contact = data;
			for(var i=0;i<data.activities.length;i++){
				for(var j=0;j<$scope.contact.activities[i].externalParticipants.length;j++){
					if($scope.contact.activities[i].externalParticipants[j].id==Number(getContactId()))
						$scope.contact.activities[i].externalParticipants[j].status='inactive';
				}
			}
			$scope.contact.fullName = $scope.contact.firstName +" "+$scope.contact.lastName;
		});
		$scope.input= {mail :'' ,phone :''};
		$scope.mailAlreadyExists = false;
		
		$scope.showGrid=false;
		$timeout(function(){
			$scope.showGrid=true;
		})
	}
	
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
		        	return $scope.contact;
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
    
	
	/*******************************************************************************************/

	  /*** 	Relation grid ****/
    
    $scope.roleOptions = {
    		edit : function(entity){
    			$scope.addRelation(entity,true);
    		},
    		add : function () {
    			$scope.addRelation();
    		},
    		scrollable:true,
    		title : "relations",
    		content :"relation",
    		withFixedHeaderSmall: true
    };
    
    /** Solution Temporaire **/
//    $scope.$watch("contact.relations",function(){
//    	$scope.roleOptions.getTotalItems = $scope.contact.relations.length; 
//    },true);
    
    $scope.$watch("contact.activities",function(){
    	$scope.activityOptions.getTotalItems = $scope.contact.activities.length; 
    },true);
    /****************************/
    
    $scope.relationsColumnDefs = [
	{
		field : 'name.name',
		displayName:'Name',
		headerCellLabel :'Name',
		minWidth:'80'
	},
    {
		field : 'role.value',
		displayName:'Role',
        headerCellLabel :'Role',
        minWidth:'60'
    },
	{
		field : 'description',
		headerCellLabel :'Description',
		minWidth:'70',
        cellFilter: 'htmlToPlaintext',
	},
	];
    
//    $scope.relationPaginationOptions={
//			itemsPerPage : 3
//	}
    
    
    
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
				$scope.refresh() ;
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
	
	
	$scope.actitivityControl = {addFunction: $scope.addActivity};	
	$scope.relationControl = {addFunction: $scope.addRelation} ;
	
	/***	Scroll betwen accordions ***/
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
	
	
	
	/***	Activities grid ****/
    
	 $scope.activityOptions ={
			 edit : function(entity){
				 $scope.addActivity(entity,true,false);
			 },
			 add : function() {
				 $scope.addActivity();
			 },
			 scrollable:true,
			 title:"activities",
			 content:"activity",
			 withFixedHeaderSmall: true
	 }

	 $scope.activitiesColumnDefs = [
	{
		field: 'introducedDate',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',
	    minWidth:'120',
	    headerCellLabel : 'Date',
	    defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},    
	{
		field: 'internalParticipants',
	    isMultiple: true,
	    type: 'object',
	    cellClass:'multiple-col',
	    headerCellLabel : 'Internal Participants',
	    minWidth:'160',
	    cellTemplate : '<div class="content-participant">'+
					   '<span class="{{col.field}} row-col">'+
					   '<span ng-repeat="item in row.entity[col.field]">'+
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
	    		return participant.firstName + " " + participant.lastName ;
	    	}
	    }		  
	},
	{
		field: 'externalParticipants',
	    isMultiple: true,
	    type: 'object',
	    cellClass:'multiple-col',
	    minWidth:'160',
	    headerCellLabel : 'External participants',
	    cellTemplate : '<div class="content-participant">'+
					   '<span class="{{col.field}} row-col">'+
			           '<span ng-repeat="item in row.entity[col.field]">'+
			           '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			           '</span>'+
			           '</span></div>'+
			           '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			           '<script type="text/ng-template" id="externalTpl.html">'+
			           '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{grid.appScope.externalParticipants(item)+"."}}</span>' +
			           '</script></div>',
	    columnFunctions :	{
	    	externalParticipants : function(participant){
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
					   '<span ng-repeat="item in row.entity[col.field]">'+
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
		displayName:'Type',
		minWidth:'120',
	    headerCellLabel : 'Type',
	},
	{
		field: 'subject',
		minWidth:'130',
		headerCellLabel : 'Subject',
	},
	{
		field: 'notes',
	    headerCellLabel : 'Notes',
	    minWidth:'120',
        cellFilter: 'htmlToPlaintext',
	},                   
	];
	                                
//	 $scope.activityPaginationOptions={
//				itemsPerPage : 4
//		} 
//	 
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
		};
		/******************************************************************************************************************************************	
		 * **************************************************************************************************
		 * ***************************************************************************************************************************************/
		$scope.getTextEditor = function(field,el){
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
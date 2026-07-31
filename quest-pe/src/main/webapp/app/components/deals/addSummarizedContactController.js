app.controller('addSummarizedContactController',function($scope,$timeout,$uibModalInstance,AfricinvestEntity,uibDateParser,Contact,$uibModal,company){

	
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
	$scope.show = false;
	$scope.contact={
			firstName:undefined,
			lastName : undefined,
			type:undefined,
			employedBy : undefined,
			mails:[],
	};
	if(company){
		$scope.contact.employedBy = company;
		$scope.show = true;
	}
	$scope.input= {mail :undefined};
	$scope.mailAlreadyExists = false;
	
	var contactFactory = new Contact();
	var africinvestEntityFactory = new AfricinvestEntity() ;
	contactFactory.getParameters().then(function(data){
		$scope.contactParameter = data;
	})
		
		
	/**	to enable modal draggable	**/
    setTimeout(function () {
      $scope.draggableModal = {handle: ".modal-header", scroll:false } ;
      $('.modal-dialog').draggable($scope.draggableModal);
    },500);
    
	 /**Close Modal**/
	 $scope.cancel = function(){
		 $uibModalInstance.dismiss()
	 };
	 
	/** Function to filter main mail  in array **/
	$scope.filterMainCoordination = function () {
		console.log("$scope.contact.mails==>",$scope.contact.mails);
		$scope.contact.mails = $scope.contactMails.filter(function (email) {
			if (email !== $scope.contact.mainMail){
				return email;
			}
		});
	}

	 
	 /**	save contact	**/
	 $scope.save = function(){
		 if($scope.contact.mails.length>0)
			 $scope.filterMainCoordination ();
//		 $scope.contact.mails = $scope.contactMails;
		contactFactory.save($scope.contact).then(function(data){
			$uibModalInstance.close(data);
		});
	};
	 
	 /***	addCompany and refresh employed by ***/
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
					$scope.contact.employedBy= addedCompany;
				}
			})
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
								$scope.contactMails=[];
//							var contactMail={mainMail:null,mail:$scope.input.mail}
							var indx = $scope.contactMails.indexOf($scope.input.mail);
							if (indx > -1){
							  $scope.contactMails[indx] = $scope.input.mail ;
							  
							  $scope.editCoordinationMail = false ;
							} else if ($scope.editCoordinationMail == true){					
							  var indxMail = $scope.contactMails.indexOf($scope.coordinationToEdit);
							  $scope.contactMails[indxMail] = $scope.input.mail ;
							  if ($scope.coordinationToEdit == $scope.contact.mainMail) {
								  $scope.contact.mainMail = $scope.input.mail ;
							  }
							  $scope.editCoordinationMail = false ;
							}else {
								if($scope.contactMails.length == 0)
									$scope.contact.mainMail = $scope.input.mail ; 

								$scope.contactMails.push($scope.input.mail);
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
		
		
		/*** Search Index of object in array ****/
		$scope.searchIdxCoordination = function (corrdination, attrToChange, attrArray){	
			var idx = $scope.contact[attrArray].reduce(function (cur, val, index){
				if( val[attrToChange] === corrdination && cur === -1 ) {
					return index;
				}
				return cur;
			},-1);
		  
			return idx ;
		};
		
		/** Select Item fom the array of phones or mails **/
		$scope.selectItem = function(coordination,attrArray,attrToChange,idx) {
			$scope.contact[attrArray].filter(function(item){
				if (item[attrToChange] == coordination)
					item.selected = true ;
				else 
					item.selected = false ;
				return item;
			});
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
		};
		
		/*** remove coordination to contact ***/
		$scope.removeContactCoordination = function(toChangeIt,coordination){
			  switch (toChangeIt) {
			    case "mail":
			    	var idx = $scope.contactMails.indexOf(coordination);
			    	$scope.contactMails.splice(idx,1);
			    	
			    	if ($scope.contactMails.length === 1) {
		    			$scope.contact.mainMail = $scope.contactMails[0] ;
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
		};
		
		/**	change Main Mail **/
		$scope.changeMainMail=function(mail){
			for(var i = 0;i<$scope.contactMails.length;i++){
				if($scope.contactMails[i]===mail)
					$scope.contact.mainMail= mail;
			}
		};
		
		/***	mails validation 	***/
		$scope.validateMails=function(){
			if (!$scope.contactMails) {
				$scope.contactMails = [];
			}
			if($scope.contactMails.length==0){
				return false ;
			}
			else{
				if($scope.contact.mainMail)
					return true ; 
				return false ; 
			}
		}
		
		$scope.employedByParameters = [] ; 
		$scope.refreshEmployedBy = function(word){
			$scope.employedByParameters = [];
			if(word){
				$scope.showEmployedBySpinner = true ;
				africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompanies(word).then(function(data){
					$scope.employedByParameters= data ; 
					$timeout(function(){					
						$scope.showEmployedBySpinner = false ;
					},700);
				})
			}
		}
		
})
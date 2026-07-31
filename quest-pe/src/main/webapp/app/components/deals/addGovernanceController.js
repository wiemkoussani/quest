app.controller('addGovernanceController',function($scope,$uibModalInstance,$timeout, $uibModal,Company,committeeType,dealId,memberToEdit,AfricinvestEntity,title){
	
	var africinvestEntityFactory = new AfricinvestEntity() ;
	$scope.isDirector = false;
	$scope.isCommitee = false;
	/***	refresh name list 	***/
	$scope.nameListParameters = [] ;
	$scope.refreshNameList = function(word){
//		$scope.himself = {
//				name : "Himself",
//				id : "",
//				type : 'OTHER'
//		};
//		$scope.nameListParameters = [];
//		$scope.other = [];
//		$scope.other.push($scope.himself);
//		$scope.nameListParameters = [...$scope.other];
		if(word){
			$scope.showNameSpinner = true;
			africinvestEntityFactory.getFoundInvestorsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				//data.push($scope.himself)
				$scope.nameListParameters = data ;
				$timeout(function(){					
					$scope.showNameSpinner = false;
				},700);
			})
		}
	}
	
	/***	refresh Representing list	***/
	$scope.representingListParameters =[] ;
	$scope.refreshRepresentingList = function(word){
		//$scope.representingListParameters = [];
		$scope.himself = {
				name : "Himself",
				id : "",
				type : 'OTHER'
		};
		$scope.representingListParameters = [];
		$scope.other = [];
		$scope.other.push($scope.himself);
		$scope.representingListParameters = [...$scope.other];
		
		if(word){
			$scope.showRepresentSpinner = true ;
			africinvestEntityFactory.getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers(word).then(function(data){
				data.push($scope.himself);
				$scope.representingListParameters = data ;
				$timeout(function(){					
					$scope.showRepresentSpinner = false ;
				},700);
			})
		}
	}
	/** Initialization **/
	$scope.member= { name : undefined, representing: undefined, startDate:(new Date()).setHours(0,0,0,0), endDate: (new Date()).setHours(0,0,0,0)};
	
	
	var companyFactory = new Company();
	
	$scope.title = title ;
	if(memberToEdit){
		$scope.title ="Edit board of directors  " ;
		if(memberToEdit.name){
			$scope.nameListParameters.push(memberToEdit.name) ;
		}
		else{
			memberToEdit.name = {name:'',id:undefined,type:'OTHER'};
			memberToEdit.name.name = "Himself";
		}
		$scope.representingListParameters.push(memberToEdit.representing) ; 
		$scope.member = memberToEdit ; 
	}
	
	if(committeeType === "DIRECTOR"){
		$scope.isDirector = true;
	}else{
		$scope.isCommitee = true;
	}
	

	/**	to enable modal draggable	**/
	setTimeout(function () {
		$scope.draggableModal = {handle: ".modal-header", scroll:false };
		$('.modal-dialog').draggable($scope.draggableModal);
	},500);
	
	/***	save 	***/
	$scope.save = function(){
		if(committeeType)
			$scope.member.type = committeeType ;
		if(typeof($scope.member.representing)!= "undefined" ){
			if($scope.member.representing.name==="Himself")
				$scope.member.himself=true;
			else
				$scope.member.himself=false;
			}
		else
			$scope.member.himself=false;
		companyFactory.saveCommitteeMember(dealId, $scope.member).then(function(data){
			$uibModalInstance.close(data) ;
		}); 
	};
	
	/** Close Modal **/
	$scope.cancel = function(){
		 $uibModalInstance.dismiss();
	};
	
	 /***	add Other Company	***/
	 $scope.addOtherCompany = function () {
	    	var modalInstance = $uibModal.open({
		        templateUrl: 'addOtherCompany.html',
		        backdrop : false,
		        windowClass: 'modal-1 sub-modal',
		        controller : 'addOtherCompanyController',
		      });
	    	modalInstance.result.then(function(result){
				if(result){
					$scope.otherCompany={
							name : result.name,
							id : result.id,
							type : 'OTHER_COMPANY'

					};
					$scope.nameListParameters.push($scope.otherCompany);
					$scope.representingListParameters.push($scope.otherCompany);
					$scope.member.name = $scope.otherCompany;
				}
			})
			
	    }
	    /***	add Summarized Contact	***/
		$scope.addSummarizedContact=function(){
			var modalInstance = $uibModal.open({
		        templateUrl: 'addSummarizedContact.html',
		        backdrop : false,
		        windowClass: 'modal-1 sub-modal',
		        controller : 'addSummarizedContactController',
		        resolve : {
		        	company : function(){
		        		return null;
			        }
		        }
		      });
			
			modalInstance.result.then(function(result){
				if(result){
					$scope.contact={
							name : result.firstName+' '+result.lastName,
							id : result.id,
							type : 'CONTACT'

					};
					$scope.nameListParameters.push($scope.contact);
					$scope.representingListParameters.push($scope.contact);
					$scope.member.name = $scope.contact;
				}
			})
		}
		
		 /***	OtherShareholder	***/
		$scope.himself=function(){
			$scope.text={
					name : "Himself",
					id : "",
					type : 'OTHER'
			};
			$scope.nameListParameters.push($scope.text);
			$scope.member.name = {name:'',id:undefined,type:'OTHER'};
			$scope.member.name.name = "Himself";
		}

});
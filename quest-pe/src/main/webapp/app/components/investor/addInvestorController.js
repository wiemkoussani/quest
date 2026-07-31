app.controller('addInvestorController',function($scope,$uibModal,Investor,RedirectionFactory,NotificationMsg,$timeout,$window,$document,$rootScope,AfricinvestEntity){
	$scope.showLastLevelCountry=true;

	/***	Scroll between accordions ***/
	var container = angular.element($window) ;
	var africinvestFactory= new AfricinvestEntity();
	$scope.scrollToOffset = 67 ;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: [],
		    pluginsEnabled: null,
	        placeholderText: '',
	}
	container.bind("scroll",function(){
		if (this.pageYOffset >100)			
			angular.element(".header-navigation").addClass("fixed-header-nav");
		else {			
			angular.element(".header-navigation").removeClass("fixed-header-nav").removeClass("full-header");  
			$scope.scrollToOffset = 67 ;
		}
	});
	
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	/************************	Initialization	*******/
	var investorFactory = new Investor();
	$scope.title = "New investor";
	
	investorFactory.getInvestorProfileParameters().then(function(data){
		$scope.profileParameters = data ; 
	})
	
	
	$scope.refreshOtherCompaniesContactsParameters = function(word,idx){
		if(word){
			$scope.showPlacementAgentLoader = true ;
			africinvestFactory.getFoundOtherCompaniesContacts(word).then(function(data){
				$scope.placementAgent =[];
				$scope.placementAgent = data;
				$timeout(function(){
					$scope.showPlacementAgentLoader = false ;
				},1500);
			})
		}
	}
	
	
	
	
	

    
	/************************************	 Relation **********************************************/
	$scope.relationsColumnDefs=[
		{
			field : 'name.name',
		    headerCellLabel :'Name',
		    minWidth:'120'
		},
		{
			field : 'role.value',
		    headerCellLabel :'Role',
		    minWidth:'110'
		},
		{
			field : 'type.value',
		    headerCellLabel :'Type',
		    minWidth:'100'
		},	
		{
			field : 'description',
		    headerCellLabel :'Description',
		    minWidth:'120',
	        cellFilter: 'htmlToPlaintext',
		},
		{
			field : 'fund.name',
		    headerCellLabel :'Fund name',
		    minWidth:'110'
		}
	];
	
	$scope.relationsOptions= {
			edit : function(entity){
				for(var i = 0 ; i < $scope.investor.relations.length; i++){
					if ($scope.investor.relations[i].id == entity.id){
						index = i;
						break
					}
				}
				$scope.addRelation(entity,index);
			}, 
			add : function () {
				$scope.addRelation();
			},
			scrollable:true,
			title : "relations",
			content: "relation"
	}
	
	$scope.relationsPaginationOptions= {
			itemsPerPage : 10
	};
	
	$scope.addRelation= function(relation,index) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addRelation.html',
	        backdrop : false,
	        resolve : {
		        relationToEdit : function(){
		        	return angular.copy(relation);
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addRelationController',
	      });
		
		modalInstance.result.then(function(resultRelation){
			if(typeof index === 'undefined')
			{
				$scope.investor.relations.push(resultRelation);
			}
			else{
				$scope.investor.relations[index] = resultRelation;
			}
		})
	}
	
	
    /******************************************************/
	
	$scope.investorParameter={};
	$scope.investor={};
	$scope.investor.countries = [];
	$scope.investor.activities = [];
	$scope.investor.activities.documents = [];
	$scope.investor.vehicles = [];
	$scope.investor.relatedFunds = [];
	$scope.investor.relations = [];
	$scope.investor.bankAccounts = [];
	$scope.investor.fundRaising = [];
	$scope.investor.fundContacts = [];
	
	/***********	add inside accordion	**********/
	$scope.relationsControl = {addFunction: $scope.addRelation} ;
	$scope.vehiclesControl = {addFunction : $scope.addVehicle};
	$scope.relatedFundsControl = {addFunction : $scope.addRelatedFund};
	$scope.activitiesControl = {addFunction : $scope.addActivity};
	$scope.BanksControl = {addFunction : $scope.addBank};
	$scope.contactsControl = {addFunction : $scope.addContact}
	
	
	
	$scope.showGrid=true;

	
	/**	 	save profile	 **/
	$scope.save = function(){
		investorFactory.saveInvestor($scope.investor).then(function(data){
			$rootScope.ShowSuccessNotification=true ; 
			RedirectionFactory.redirectToInvestorDetails(data);
		})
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
		        	var textToEdit = angular.copy($scope.investor[field]);
		        	return textToEdit;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
			$scope.investor[field] = result;
		})
	}

})
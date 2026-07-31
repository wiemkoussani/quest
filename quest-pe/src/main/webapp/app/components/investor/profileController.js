app.controller('profileController',function($scope,$window,$document,$rootScope,$uibModal,Investor,$stateParams,$timeout,NotificationMsg,$rootScope,RedirectionFactory,AfricinvestEntity){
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
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.scrollToContainer =  function(){
		if($document.scrollTop() > 100)
			$scope.scrollToOffset = 35 ;
	};
	
	if($rootScope.ShowSuccessNotification==true){
        $timeout(function(){
            NotificationMsg.successMsg('Success','Investor saved successfully');
            $rootScope.ShowSuccessNotification=false;
        },100)
    }
	
	/************************	Initialization	*******/
	var investorFactory = new Investor();
	$scope.investorId = $scope.getId() ; 
	$scope.refreshProfile = function(){
		$scope.loaderPage = true ;
		investorFactory.getInvestor($scope.investorId).then (function(data){
			$scope.investor = data;
			$scope.title = $scope.investor.institutionName;				
			$scope.loaderPage = false ;
			
		})
		
	}
	
	$scope.refreshProfile();
	
	investorFactory.getInvestorProfileParameters().then(function(data){
		$scope.profileParameters = data ; 
	})
	
	/************************************	 Relation **********************************************/
	$scope.relationsColumnDefs=[
		{
			field : 'name.name',
			displayName:'Name',
		    headerCellLabel :'Name',
		    minWidth:'120'
		},
		{
			field : 'role.value',
			displayName:'Role',
		    headerCellLabel :'Role',
		    minWidth:'110'
		},
		{
			field : 'type.value',
			displayName:'Type',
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
			displayName:'Fund name',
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
			remove : function(row){
					var message="Do you really want to delete this investor ?";
					var popupType = popupTypesEnum.CONFIRMATION;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertInvestorList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertInvestorListController',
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
	    				for(var i = 0 ; i < $scope.investor.relations.length; i++){
	    					if ($scope.investor.relations[i].id == row.id){
	    						$scope.investor.deletedRelations.push(row.id);
	    						$scope.investor.relations.splice(i,1);
	    						break
	    					}
	    				}
    			})
    		},
			scrollable:true,
			title : "relations",
			content: "relation"
	}
	
	$scope.relationsPaginationOptions= {
			itemsPerPage : 3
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
	$scope.investor.deletedRelations = [];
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
				 NotificationMsg.successMsg('Success','Investor updated');
				 investorFactory.getInvestor($scope.investor.id).then (function(data){
					$scope.investor = data;
				 })
		})
	}
	
	
	/***	Cancel	****/
	$scope.cancel = function(){
		$scope.showGrid=false;
		  $timeout(function(){
		if($scope.investor.id){
			investorFactory.getInvestor($scope.investor.id).then (function(data){
				$scope.investor = data;
				$scope.showGrid=true;
			 })
		}
		else{
			$scope.investor = {'about':'','adress':'','countries':[],'institutionName':'','relations':[],'website':''};
			$scope.showGrid=true;
		}
		$scope.profileForm.$setPristine();
		  },1000)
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
})
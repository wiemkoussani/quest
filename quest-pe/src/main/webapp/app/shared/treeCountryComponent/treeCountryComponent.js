app.directive("treeCountryComponent",function($timeout,$document){
	return {
		templateUrl: '/africinvest-erp/v1/app/shared/treeCountryComponent/treeCountryComponent.html',
		restrict: 'E',
		scope : {
			model :'=',
			regions :'=',
			isFullPercentageLocation :'=?',
			isRequired:'=?',
			isDisabled:'=?',
			showPercentage:'=?',
			showLastLevelCountry:'=?',
	    },
	    link : function(scope,elem) {
	    	
	    	
	    	/**  Fn to close the tree control **/
	    	scope.hideTree = function() {
	    		var treeControl = elem.find('treecontrol');
    			var closeIconTree = angular.element('tree-country-component .close-icon');
    			
    			treeControl.removeClass("fadeInUp").addClass("fadeOut");
    			closeIconTree.removeClass("fadeInUp").addClass("fadeOut");	    			
    			
    			scope.openTree = false ;
	    	}
	    	
	    	/** open && close state of tree **/
	    	scope.stateTreeControl = function () {
	    		if(!scope.isDisabled){
	    			scope.openTree = !scope.openTree ;
	    			if(!scope.openTree){ 
	    				scope.hideTree();
	    			}
	    		}
	    	}

	    	/** close dropdown list outside the element **/
//	    	$document.on('click',function(e){
//	    		if(!$(e.target).closest('tree-country-component').length){
//	    			scope.hideTree();	
//	    			scope.$apply();
//	    		}
//	    	});
	    	
	    	/** close dropdown list while tabulation **/
	    	$document.on('focus click', 'input, textarea, button',function(e){
	    		if(!$(e.target).closest('tree-country-component').length){
	    			scope.hideTree();
	    			$timeout(function(){
	    				scope.$apply();
	    			});    			
	    		}
	    	});
	    },
	    controller : function($scope,$filter){
	    	
	    	/***	initialize  data 	***/
	     	$scope.countries= {result:[]}; 
	     	$scope.sum=0;
	     	
	     	$scope.isFullPercentageLocation=false;
	    	$scope.$watch('regions',function(val){
	    		if($scope.regions){
	    			$scope.countryParameter = [];
	    			$scope.countriesList = [];
	    			$scope.treeData = [];
	    			for(var i = 0; i<$scope.regions.length;i++){
	    				var redionDto = $scope.regions[i];
	    				var region= {id:redionDto.id, name: redionDto.name,  children: [],level:1} ;
	    				for(var j=0;j<redionDto.subRegions.length;j++){
	    					if(redionDto.subRegions[j].active){
		    					var subRegin = {id:redionDto.subRegions[j].id, name:redionDto.subRegions[j].name,  children: [],level:2 };
		    					var countries = redionDto.subRegions[j].countries;
		    					for(var k=0; k< countries.length;k++){
		    						if(countries[k].active){
			    						var country = {id:countries[k].id , name:countries[k].name,  children: [],level:3 };
			    						subRegin.children.push(country)
			    						
//			    						var location = {id:"",locationDto:{id: countries[k].id, name : countries[k].name},percent:"" };
			    						var location = {id: countries[k].id, name : countries[k].name,percent:"",level:3 };
			    						$scope.countryParameter.push(location);
		    						}
		    					}
		    					region.children.push(subRegin);
//		    					var location ={id:"",locationDto:{id: subRegin.id, name : subRegin.name},percent:""} ;
		    					var location ={id: subRegin.id, name : subRegin.name,percent:"",level:2} ;
		    					$scope.countryParameter.push(location);
	    					}
	    				}
	    					    					
	    				$scope.treeData.push(region);
//	    				var location = {id:"",locationDto:{id: region.id, name : region.name},percent:""} ;
	    				var location = {id: region.id, name : region.name,percent:"",level:1} ;
	    				$scope.countryParameter.push(location);
	    				
	    				
	    			}
	    		}
	    	});
	    	
	    	$scope.$watch('model',function(newModel,oldModel){
	    			
	    		if(oldModel){
	    			for (var i = 0; i < oldModel.length; i++) {
		    			 if(!(($filter("filter")(newModel, {name:oldModel[i].name})).length)){ 
		    				 oldModel[i].percent="";
		    			 }
		    		 }	
	    		}
	    		 
	    		if($scope.model){
	    			$scope.countries.result = $scope.model ; 
	    			if($scope.sum!=100){
	    			$scope.sum=0;
	    			for(var i = 0; i<newModel.length;i++){
	    				if(typeof(newModel[i].percent)!="undefined")
	    				$scope.sum+=parseInt(newModel[i].percent);
	    			}
	    			}
	    			if($scope.sum==100){
	    				$scope.isFullPercentageLocation=true;
	    				$scope.$emit('isFullPercentageLocationChanged', $scope.isFullPercentageLocation);
	    			}
	    			else{
	    				$scope.isFullPercentageLocation=false;
	    				$scope.$emit('isFullPercentageLocationChanged', $scope.isFullPercentageLocation);
	    			}
	    		}
	    	});
	    	
	    	$scope.$watch('countries.result',function(val){
	    		if($scope.countries.result){
	    			$scope.model = $scope.countries.result;
	    		}
	    		if($scope.treeData){
	    		for(var i = 0; i<$scope.treeData.length;i++){
	    			var region=$scope.treeData[i];
	    			var selectedRegion=($filter("filter")($scope.countries.result, {name:region.name}))[0];
	    			if(selectedRegion)
	    				region.percent=selectedRegion.percent;
	 
	    			for(var j=0;j<region.children.length;j++){
	    				var subRegion=region.children[j];
	    				var selectedSubRegion=($filter("filter")($scope.countries.result,{name:subRegion.name}))[0];
	    				if(selectedSubRegion)
		    				subRegion.percent=selectedSubRegion.percent;
	    				
	    				for(var k=0;k<subRegion.children.length;k++){
	    					var country=subRegion.children[k];
	    					var selectedCountry=($filter("filter")($scope.countries.result,{name:country.name}))[0];
	    					if(selectedCountry)
			    				country.percent=selectedCountry.percent;
	    				}
	    				
	    			}
	    			
	    		}
	    		}
	    		
	    		
	    	})
	    	
	    	$scope.$watch('isDisabled',function(){
	    		$scope.disabled = $scope.isDisabled;
	    	})
	    	
	    	/** Get word **/ 
	    	$scope.getPattern = function (pattern) {
	    		if (pattern)
	    			 $scope.countriesList = $scope.countryParameter;
	    		else 
	    			 $scope.countriesList = [];
	    		
	    	}
	    	
	    	/***	push select element of tree in ui select ***/
	    	$scope.showSelected=function(node){
	    		if(($scope.showLastLevelCountry && node.level==3)|| !$scope.showLastLevelCountry){
	    			if($scope.countries.result && !$scope.countries.result.length)
						$scope.countries.result= [];
					if(!$scope.existInList(node,$scope.countries.result))
						$scope.countries.result.push(node);
	    		}
	    		
	    	};
	    	
	    	
	    	 /****	Country tree 	***/
			$scope.existInList = function (element,list){
			    for(var i=0; i<list.length;i++){
			      if(list[i].id===element.id && list[i].name===element.name){
			        return true ; 
			      }
			    }
			    return false ;
			};
			
			$scope.showInput = function (){
				$scope.showInputPercentage=true;
			}
			
			$scope.addPercent = function (element){
				$scope.showInputPercentage=false;
				$scope.sum=0;
				$filter("filter")($scope.countries.result, {name:element.name})[0].percent=element.percent;
				for(var i=0;i<$scope.countries.result.length;i++){
					if(typeof($scope.countries.result[i].percent)!="undefined"){
						$scope.sum+=$scope.countries.result[i].percent;}
				}
				if($scope.sum==100){
					$scope.isFullPercentageLocation=true;
					$scope.$emit('isFullPercentageLocationChanged', $scope.isFullPercentageLocation);
				}
				else{
					$scope.isFullPercentageLocation=false;
					$scope.$emit('isFullPercentageLocationChanged', $scope.isFullPercentageLocation);
				}
			};
			
	    }
	}
})
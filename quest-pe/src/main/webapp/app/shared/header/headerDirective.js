app.directive('header', function(){
    return {
      restrict: 'E',
      scope:{
    	collapseSidebar: "&"  
      },
      templateUrl:'/africinvest-erp/v1/app/shared/header/header.html',
      link:function (scope) {
    	   scope.notificationMenu =  angular.element('.notifcation .dropdown-menu')
    	   scope.notificationMenu.on("click",function(e){
    		   if(e.target.id !== "see-results")  
    			   e.stopPropagation();
    	   });
    	   
    	   scope.countKey = 0 ;
    	   scope.navAutocomplete = function(e) {
    		   var keyPressed = e.which || e.keyCode ;
    		   var searchedItems = angular.element('.searched-item');
    		   
    		   searchedItems.removeClass("active-item");
    		   
    		   if (searchedItems.length > 0) {
			     
    			 if (keyPressed == 38) {
			       if (scope.countKey > 0 ) {
			    	   scope.countKey-- ;
			    	   searchedItems.eq(scope.countKey).addClass("active-item"); 
			       }
				 }
    			 
				 if (keyPressed == 40) {
				   if(scope.countKey < searchedItems.length) {					   
					   searchedItems.eq(scope.countKey).addClass("active-item");
					   scope.countKey++ ;
				   }	 
				 }
  
    		   } 
    		   
    	   } 
      },
      controller : function ($scope,GlobalSearch,RedirectionFactory,Notification,User,$timeout,$window) {
    	  /** Search autocomplete **/
    		$scope.showSearchResults = false ;
    		$scope.search = false ;
    		$scope.notifocations = [];
    		$scope.openSearchResults = function (state) {
    			$scope.element = angular.element("#searchInput");
    			
    			if($scope.search)
    				state = $scope.search ;
    			
    			$scope.showSearchResults = state ;
    			
    			if (state) {
    				$scope.element.animate({width:"75%"},350);
    			}else {
    				$scope.element.animate({width:"27%"},350);
    			}		
    		}
    		
    		/** Proceed Search **/
    		$scope.keyword = "" ;
    		$scope.proceedSearch = function (keyword) {
    			$scope.search = true ;
    			$scope.showSearchResults = false ;
    			RedirectionFactory.redirectToGlobalSearch(keyword);
    			$timeout(function(){
    				location.reload();
    			},200)
    		}
    		
    		/** Search results in autocomplete **/
    		$scope.searchRelatedKeyword = function (keyword) {
    			var globalSearch = new GlobalSearch();
    			globalSearch.getGlobalSearch(keyword,true).then(function(data){
    				$scope.results = data;
    			});
    		}
    		var notificationFactory = new Notification();
    		$scope.getNotification = function(){
    			notificationFactory.getPartialNotifications().then(function(data){
        			$scope.notifications = data;
        			for(var i=0;i<$scope.notifications.length;i++){
        				var date = new Date($scope.notifications[i].date);
        				$scope.notifications[i].date = ('0' + date.getDate()).slice(-2)
    					+ '-' + ('0' + (date.getMonth() + 1)).slice(-2)
    					+ '-' + date.getFullYear();
        			}
        		})
        		
        		$scope.allNotifications = function(){
        			RedirectionFactory.redirectToNotifications();
        		}
    		}
    		
    		/*** Remove selected notification ***/
    		$scope.deleteNotification = function(notif){
    			for(var i=0;i<$scope.notifications.length;i++){
    				if($scope.notifications[i].id == notif.id)
    				$scope.notifications.splice(i,1);
    			}
    			notificationFactory.deleteNotification(notif.id) ;
    			$scope.size--;
    		}
    		
    		/** user Name **/
    		$scope.user={};
    		var userFactory = new User();
    		userFactory.getUser().then(function(data){
    			$scope.user=data;
    			if($scope.user.imageDto != null){
    				$scope.user.imageDto.path="../../files/"+ $scope.user.imageDto.uniqueName ;
    			}
    			else {
    				$scope.user.imageDto={};
    				$scope.user.imageDto.path="../../files/matureman1.png";
    			}
    		})
    		
    		notificationFactory.getNotificationNumber().then(function(data){
        			$scope.size = data.size;
        		})
    }
  }
});

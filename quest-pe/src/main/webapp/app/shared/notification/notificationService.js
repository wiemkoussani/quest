app.service("NotificationMsg", function($rootScope) {
  this.successMsg = function(title,content) {
	var notify = {
		type: 'success',
		title: title,
		content: content,
		timeout: 5000
	};
	$rootScope.$emit('notify', notify);
  };
  
  this.dangerMsg = function(title,content) {
	var notify = {
		type: 'error',
		title: title,
		content: content,
		timeout: 5000
	};
	$rootScope.$emit('notify', notify);  
  };
  
  this.informationMsg = function(title,content) {
	var notify = {
		type: 'info',
		title: title,
		content: content,
		timeout: 5000
	};
	$rootScope.$emit('notify', notify);	  
  };
  
  this.warningMsg = function(title,content) {
	  var notify = {
		  type: 'warning',
		  title: title,
		  content: content,
		  timeout: 5000
	  };
	  $rootScope.$emit('notify', notify);
  };
});
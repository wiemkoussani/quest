app.factory('ResetPassword',['ResetPasswordResource',function(ResetPasswordResource){
	
    function ResetPassword(resetPasswordData) {
        if (resetPasswordData) {
            this.setData(resetPasswordData);
        }
    };
	
    ResetPassword.prototype ={
    		setData: function(resetPasswordData) {
    			angular.extend(this, resetPasswordData);
    		},
            checkEmailExistance: function(email) {
                return ResetPasswordResource.resetPassword.save(email).$promise;
            },
            sendResetPasswordUrl: function(email) {
            	return ResetPasswordResource.resetPassword.save({criteria : "sendResetPasswordUrl"},email).$promise;
            },
            resetFirstPassword: function(passwordObject){
            	return ResetPasswordResource.resetPassword.save({criteria : "resetFirstPassword"},passwordObject).$promise;
            }
    }
    return ResetPassword;
}])
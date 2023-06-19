/**
 * 
 */
package vn.paytech.entities;

import com.google.gson.Gson;
import com.google.gson.annotations.Expose;

/**
 * @author Admin
 *
 */
public class ExecutionPayment {

	@Expose String 	requestId;
	@Expose String 	accountId;
	@Expose String 	partnerId;
	@Expose String 	providerId;
	@Expose String 	methodId;
	@Expose String 	orderId;
	@Expose String 	transactionId;
	@Expose String 	status;
	@Expose String 	resourceId;
	@Expose String 	type;
	
	@Expose long 	paymentAmount = 0;
	@Expose long 	reloadTime = 0;
	@Expose int 	reloadCount = 0;
	@Expose String 	callback;

	
	public String getType() {
		return type;
	}



	public void setType(String type) {
		this.type = type;
	}



	public String getRequestId() {
		return requestId;
	}



	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}



	public String getAccountId() {
		return accountId;
	}



	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}



	public String getPartnerId() {
		return partnerId;
	}



	public void setPartnerId(String partnerId) {
		this.partnerId = partnerId;
	}



	public String getProviderId() {
		return providerId;
	}



	public void setProviderId(String providerId) {
		this.providerId = providerId;
	}



	public String getMethodId() {
		return methodId;
	}



	public void setMethodId(String methodId) {
		this.methodId = methodId;
	}



	public String getOrderId() {
		return orderId;
	}



	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}



	public String getTransactionId() {
		return transactionId;
	}



	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}



	public Long getPaymentAmount() {
		return paymentAmount;
	}



	public void setPaymentAmount(Long paymentAmount) {
		this.paymentAmount = paymentAmount;
	}



	public String getStatus() {
		return status;
	}



	public void setStatus(String status) {
		this.status = status;
	}



	public String getResourceId() {
		return resourceId;
	}



	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}



	public long getReloadTime() {
		return reloadTime;
	}



	public void setReloadTime(long reloadTime) {
		this.reloadTime = reloadTime;
	}



	public int getReloadCount() {
		return reloadCount;
	}



	public void setReloadCount(int reloadCount) {
		this.reloadCount = reloadCount;
	}



	public String getCallback() {
		return callback;
	}



	public void setCallback(String callback) {
		this.callback = callback;
	}



	public String toJSON() {
		String json = "";
		try {
			Gson gson = new Gson();
			json = gson.toJson(this);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return json;
	}

}

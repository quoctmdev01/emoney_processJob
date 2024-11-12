package vn.paytech.entities;

import com.google.gson.Gson;

public class Transaction {

	String	transactionId;
	String	orderId;
	String 	refer;
	//
	String 	accountId;
	String 	partnerId;
	String 	providerId;
	String 	referenceId;
	//
	String 	productId;
	String 	type;
	String 	target;
	long	amount			=	0;
	long	quantity		=	0;
	//
	double	fix				=	0;
	double	rate			=	0;
	//
	String	status;
	String 	oldStatus;
	String 	message;
	String 	reason;
	//
	long	queryAmount		=	0;
	long	paymentAmount	=	0;
	long	reverseAmount	=	0;
	//
	int		reloadCount		=	0;
	long	reloadTime		=	0;
	//
	int		priority		=	0;
	int		retry			=	0;
	
	String requestId;
	
	public int getRetry() {
		return retry;
	}
	public void setRetry(int retry) {
		this.retry = retry;
	}
	public String getTransactionId() {
		return transactionId;
	}
	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	public String getRefer() {
		return refer;
	}
	public void setRefer(String refer) {
		this.refer = refer;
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
	public String getProductId() {
		return productId;
	}
	public void setProductId(String productId) {
		this.productId = productId;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getTarget() {
		return target;
	}
	public void setTarget(String target) {
		this.target = target;
	}
	public long getAmount() {
		return amount;
	}
	public void setAmount(long amount) {
		this.amount = amount;
	}
	public long getQuantity() {
		return quantity;
	}
	public void setQuantity(long quantity) {
		this.quantity = quantity;
	}
	public double getFix() {
		return fix;
	}
	public void setFix(double fix) {
		this.fix = fix;
	}
	public double getRate() {
		return rate;
	}
	public void setRate(double rate) {
		this.rate = rate;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	public long getQueryAmount() {
		return queryAmount;
	}
	public void setQueryAmount(long queryAmount) {
		this.queryAmount = queryAmount;
	}
	public long getPaymentAmount() {
		return paymentAmount;
	}
	public void setPaymentAmount(long paymentAmount) {
		this.paymentAmount = paymentAmount;
	}
	public long getReverseAmount() {
		return reverseAmount;
	}
	public void setReverseAmount(long reverseAmount) {
		this.reverseAmount = reverseAmount;
	}
	public int getReloadCount() {
		return reloadCount;
	}
	public void setReloadCount(int reloadCount) {
		this.reloadCount = reloadCount;
	}
	public long getReloadTime() {
		return reloadTime;
	}
	public void setReloadTime(long reloadTime) {
		this.reloadTime = reloadTime;
	}
	public String getOldStatus() {
		return oldStatus;
	}
	public void setOldStatus(String oldStatus) {
		this.oldStatus = oldStatus;
	}
	public String getReferenceId() {
		return referenceId;
	}
	public void setReferenceId(String referenceId) {
		this.referenceId = referenceId;
	}
	public int getPriority() {
		return priority;
	}
	public void setPriority(int priority) {
		this.priority = priority;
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
	public String getRequestId() {
		return requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	
	
}

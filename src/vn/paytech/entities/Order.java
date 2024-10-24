package vn.paytech.entities;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

public class Order {

	@Expose String 	orderId;
	@Expose String 	refer;
	//
	@Expose String	accountId;
	@Expose String 	leader;
	@Expose String 	manager;
	@Expose String	partnerId;
	@Expose long	templateId;
	@Expose String 	fullname;
	@Expose String 	email;
	@Expose String	phoneNumber;
	//
	@Expose int		totalCount		=	0;
	@Expose int		queryCount		=	0;
	@Expose int		remainCount		=	0;
	//
	@Expose int		autoCharge		=	0;
	//
	@Expose long	totalAmount		=	0;
	@Expose long	queryAmount		=	0;
	@Expose long	paymentAmount	=	0;
	@Expose long	paymentFee		=	0;
	//
	@Expose long	successAmount	=	0;
	@Expose long 	reverseAmount	=	0;
	//
	@Expose String	campaignId;
	@Expose String 	promoCode;
	@Expose long 	promoValue		=	0;
	//
	@Expose long	discountAmount		=	0;
	@Expose long 	commissionAmount	=	0;
	//
	@Expose String 	status;
	@Expose String 	message;
	@Expose String 	reason;
	//
	@Expose long 	priority			=	0;
	@Expose long 	createdTime			=	0;
	//
	@Expose long 	numberOfCycle		=	0;
	@Expose String 	paymentCycle;
	@Expose String 	execRequestId;
	//
	public String toJSON() {
		String json = "";
		try {
			Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
			json = gson.toJson(this);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return json;
	}
	//
	public long getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(long createdTime) {
		this.createdTime = createdTime;
	}
	public String getOrderId() {
		return orderId;
	}

	public int getAutoCharge() {
		return autoCharge;
	}

	public void setAutoCharge(int autoCharge) {
		this.autoCharge = autoCharge;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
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

	public String getLeader() {
		return leader;
	}
	public void setLeader(String leader) {
		this.leader = leader;
	}
	public String getManager() {
		return manager;
	}
	public void setManager(String manager) {
		this.manager = manager;
	}
	public String getPartnerId() {
		return partnerId;
	}

	public void setPartnerId(String partnerId) {
		this.partnerId = partnerId;
	}
	
	public long getTemplateId() {
		return templateId;
	}
	public void setTemplateId(long templateId) {
		this.templateId = templateId;
	}
	public int getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}

	public int getQueryCount() {
		return queryCount;
	}

	public void setQueryCount(int queryCount) {
		this.queryCount = queryCount;
	}
	
	public synchronized void setQueryCount(int count, boolean sync) {
		queryCount = queryCount + count;
	}

	public int getRemainCount() {
		return remainCount;
	}

	public void setRemainCount(int remainCount) {
		this.remainCount = remainCount;
	}
	
	public synchronized void setRemainCount(int count, boolean sync) {
		this.remainCount = remainCount + 1;
	}

	public long getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(long totalAmount) {
		this.totalAmount = totalAmount;
	}
	
	public synchronized void setTotalAmount(long amount, boolean sync) {
		totalAmount = totalAmount + amount;
	}

	public long getQueryAmount() {
		return queryAmount;
	}

	public void setQueryAmount(long queryAmount) {
		this.queryAmount = queryAmount;
	}
	
	public synchronized void setQueryAmount(long amount, boolean sync) {
		queryAmount = queryAmount + amount;
	}

	public long getPaymentAmount() {
		return paymentAmount;
	}

	public void setPaymentAmount(long paymentAmount) {
		this.paymentAmount = paymentAmount;
	}
	
	public synchronized void setPaymentAmount(long amount, boolean sync) {
		paymentAmount = paymentAmount + amount;
	}

	public long getPaymentFee() {
		return paymentFee;
	}

	public void setPaymentFee(long paymentFee) {
		this.paymentFee = paymentFee;
	}

	public long getSuccessAmount() {
		return successAmount;
	}

	public void setSuccessAmount(long successAmount) {
		this.successAmount = successAmount;
	}
	
	public synchronized void setSuccessAmount(long amount, boolean sync) {
		successAmount = successAmount + amount;
	}

	public long getReverseAmount() {
		return reverseAmount;
	}

	public void setReverseAmount(long reverseAmount) {
		this.reverseAmount = reverseAmount;
	}
	
	public synchronized void setReverseAmount(long amount, boolean sync) {
		this.reverseAmount = reverseAmount + amount;
	}

	public String getCampaignId() {
		return campaignId;
	}

	public void setCampaignId(String campaignId) {
		this.campaignId = campaignId;
	}

	public String getPromoCode() {
		return promoCode;
	}

	public void setPromoCode(String promoCode) {
		this.promoCode = promoCode;
	}

	public long getPromoValue() {
		return promoValue;
	}

	public void setPromoValue(long promoValue) {
		this.promoValue = promoValue;
	}

	public long getDiscountAmount() {
		return discountAmount;
	}

	public void setDiscountAmount(long discountAmount) {
		this.discountAmount = discountAmount;
	}

	public long getCommissionAmount() {
		return commissionAmount;
	}

	public void setCommissionAmount(long commissionAmount) {
		this.commissionAmount = commissionAmount;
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

	public long getPriority() {
		return priority;
	}

	public void setPriority(long priority) {
		this.priority = priority;
	}

	public String getFullname() {
		return fullname;
	}

	public void setFullname(String fullname) {
		this.fullname = fullname;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public long getNumberOfCycle() {
		return numberOfCycle;
	}
	public void setNumberOfCycle(long numberOfCycle) {
		this.numberOfCycle = numberOfCycle;
	}
	public String getPaymentCycle() {
		return paymentCycle;
	}
	public void setPaymentCycle(String paymentCycle) {
		this.paymentCycle = paymentCycle;
	}
	public String getExecRequestId() {
		return execRequestId;
	}
	public void setExecRequestId(String execRequestId) {
		this.execRequestId = execRequestId;
	}
	
}

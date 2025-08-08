package vn.paytech.entities;

import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

public class OrderPayment {

	@Expose String 	orderId;
	@Expose String	partnerId;
	@Expose String	accountId;
	@Expose int		mappingId;
	@Expose int		configId;
	@Expose String 	oldStatus;
	@Expose String 	status;
	@Expose String 	reason;
	@Expose int 	reloadCount;
	@Expose Date 	reloadTime;
	@Expose String 	billStatus;
	@Expose Date 	billTime;
	@Expose int 	billCount;
	@Expose String 	reconStatus;
	@Expose Date 	reconTime;
	@Expose int 	reconCount;	
	@Expose long 	createdTime =	0;
	@Expose String 	orderStatus;
	@Expose long 	queryAmount;
	@Expose long 	paymentAmount;
	@Expose long 	totalAmount;
	@Expose String	leader;
	@Expose String	manager;
	
	@Expose long		amount		=	0;
	@Expose String	batchId;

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

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getPartnerId() {
		return partnerId;
	}

	public void setPartnerId(String partnerId) {
		this.partnerId = partnerId;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public int getMappingId() {
		return mappingId;
	}

	public void setMappingId(int mappingId) {
		this.mappingId = mappingId;
	}

	public int getConfigId() {
		return configId;
	}

	public void setConfigId(int configId) {
		this.configId = configId;
	}

	public String getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(String oldStatus) {
		this.oldStatus = oldStatus;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public int getReloadCount() {
		return reloadCount;
	}

	public void setReloadCount(int reloadCount) {
		this.reloadCount = reloadCount;
	}
	
	public Date getReloadTime() {
		return reloadTime;
	}

	public void setReloadTime(Date reloadTime) {
		this.reloadTime = reloadTime;
	}

	public long getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(long createdTime) {
		this.createdTime = createdTime;
	}

	public String getBillStatus() {
		return billStatus;
	}

	public void setBillStatus(String billStatus) {
		this.billStatus = billStatus;
	}

	public Date getBillTime() {
		return billTime;
	}

	public void setBillTime(Date billTime) {
		this.billTime = billTime;
	}

	public int getBillCount() {
		return billCount;
	}

	public void setBillCount(int billCount) {
		this.billCount = billCount;
	}

	public String getReconStatus() {
		return reconStatus;
	}

	public void setReconStatus(String reconStatus) {
		this.reconStatus = reconStatus;
	}

	public Date getReconTime() {
		return reconTime;
	}

	public void setReconTime(Date reconTime) {
		this.reconTime = reconTime;
	}

	public int getReconCount() {
		return reconCount;
	}

	public void setReconCount(int reconCount) {
		this.reconCount = reconCount;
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

	public long getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(long totalAmount) {
		this.totalAmount = totalAmount;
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

	public long getAmount() {
		return amount;
	}

	public void setAmount(long amount) {
		this.amount = amount;
	}

	public String getBatchId() {
		return batchId;
	}

	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}

	
	
}

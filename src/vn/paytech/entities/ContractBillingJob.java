/**
 * 
 */
package vn.paytech.entities;

import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

/**
 * 
 */
public class ContractBillingJob {
	
	@Expose String  billId;
	@Expose String  contractId;
	@Expose String  accountId;
	@Expose String  billingCycle;
	@Expose long    amount;
	@Expose String  status;
	@Expose String  reason;
	@Expose int     reloadCount;
	@Expose Date    reloadTime;
	@Expose String  prevOrderId;
	@Expose String  orderId;
	@Expose int     isGrouped;
	@Expose Date    createdTime;
	@Expose Date    updatedTime;
	
	@Expose int    mappingId;
	@Expose String  oldStatus;
	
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

	public String getBillId() {
		return billId;
	}

	public void setBillId(String billId) {
		this.billId = billId;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getBillingCycle() {
		return billingCycle;
	}

	public void setBillingCycle(String billingCycle) {
		this.billingCycle = billingCycle;
	}

	public long getAmount() {
		return amount;
	}

	public void setAmount(long amount) {
		this.amount = amount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

	public String getPrevOrderId() {
		return prevOrderId;
	}

	public void setPrevOrderId(String prevOrderId) {
		this.prevOrderId = prevOrderId;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public int getIsGrouped() {
		return isGrouped;
	}

	public void setIsGrouped(int isGrouped) {
		this.isGrouped = isGrouped;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}

	public Date getUpdatedTime() {
		return updatedTime;
	}

	public void setUpdatedTime(Date updatedTime) {
		this.updatedTime = updatedTime;
	}

	public int getMappingId() {
		return mappingId;
	}

	public void setMappingId(int mappingId) {
		this.mappingId = mappingId;
	}

	public String getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(String oldStatus) {
		this.oldStatus = oldStatus;
	}
	
	
	

}

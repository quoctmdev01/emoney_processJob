/**
 * 
 */
package vn.paytech.entities;

import java.sql.Time;
import java.util.Date;

/**
 * 
 */
public class OrderBatch {
	
	private String batchId;
	private String batchType;
	private String status;
	private String reason;
	private String billStatus;
	private Date billTime;
	private int billCount;
	private String reconStatus;
	private Date reconTime;
	private int reconCount;
	private String acountId;
	private String leader;
	private String manager;
	private String partnerId;
	
	private Time startTime;
	private Time endTime;
	private Time startBillTime;
	private Time confirmTime;
	private Time startReconTime;
	private String result;
	
	public String getBatchId() {
		return batchId;
	}
	public void setBatchId(String batchId) {
		this.batchId = batchId;
	}
	public String getBatchType() {
		return batchType;
	}
	public void setBatchType(String batchType) {
		this.batchType = batchType;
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
	public String getBillStatus() {
		return billStatus;
	}
	public void setBillStatus(String billStatus) {
		this.billStatus = billStatus;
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

	public int getReconCount() {
		return reconCount;
	}
	public void setReconCount(int reconCount) {
		this.reconCount = reconCount;
	}
	public String getAcountId() {
		return acountId;
	}
	public void setAcountId(String acountId) {
		this.acountId = acountId;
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
	public Date getBillTime() {
		return billTime;
	}
	public void setBillTime(Date billTime) {
		this.billTime = billTime;
	}
	public Date getReconTime() {
		return reconTime;
	}
	public void setReconTime(Date reconTime) {
		this.reconTime = reconTime;
	}
	public Time getStartTime() {
		return startTime;
	}
	public void setStartTime(Time startTime) {
		this.startTime = startTime;
	}
	public Time getEndTime() {
		return endTime;
	}
	public void setEndTime(Time endTime) {
		this.endTime = endTime;
	}
	public Time getStartBillTime() {
		return startBillTime;
	}
	public void setStartBillTime(Time startBillTime) {
		this.startBillTime = startBillTime;
	}
	public Time getConfirmTime() {
		return confirmTime;
	}
	public void setConfirmTime(Time confirmTime) {
		this.confirmTime = confirmTime;
	}
	public Time getStartReconTime() {
		return startReconTime;
	}
	public void setStartReconTime(Time startReconTime) {
		this.startReconTime = startReconTime;
	}
	public String getResult() {
		return result;
	}
	public void setResult(String result) {
		this.result = result;
	}
	

}

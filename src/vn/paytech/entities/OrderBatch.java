/**
 * 
 */
package vn.paytech.entities;

import java.time.LocalTime;
import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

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
	
	private LocalTime startTime;
	private LocalTime endTime;
	private LocalTime startBillTime;
	private LocalTime confirmTime;
	private LocalTime startReconTime;
	private LocalTime readyTime;
	
	private String result;
	
	private String cycleType;
	
	private int		mappingId;
	private int		configId;
	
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
	public LocalTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalTime startTime2) {
		this.startTime = startTime2;
	}
	public LocalTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
	public LocalTime getStartBillTime() {
		return startBillTime;
	}
	public void setStartBillTime(LocalTime startBillTime) {
		this.startBillTime = startBillTime;
	}
	public LocalTime getConfirmTime() {
		return confirmTime;
	}
	public void setConfirmTime(LocalTime confirmTime) {
		this.confirmTime = confirmTime;
	}
	public LocalTime getStartReconTime() {
		return startReconTime;
	}
	public void setStartReconTime(LocalTime startReconTime) {
		this.startReconTime = startReconTime;
	}
	public String getResult() {
		return result;
	}
	public void setResult(String result) {
		this.result = result;
	}

	public String getCycleType() {
		return cycleType;
	}

	public void setCycleType(String cycleType) {
		this.cycleType = cycleType;
	}

	public LocalTime getReadyTime() {
		return readyTime;
	}

	public void setReadyTime(LocalTime readyTime) {
		this.readyTime = readyTime;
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

	
	
	

}

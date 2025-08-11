/**
 * 
 */
package vn.paytech.entities;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Date;

import com.google.gson.Gson;

/**
 * @author Admin
 *
 */

public class PaymentAuto {
	
	private String accountId;
	private String partnerId;
	private int mappingId;
	private int configId;
	private String serviceType;
	private String productType;
	private int priority;
	private String oldScanStatus;
	private String scanStatus;
	private String scanReason;
	private Date lastRunTime;
	private Date nextRunTime;
	private int transferFlag;
	private String emailTo;
	private String emailCC;
	private String emailBCC;
	private String configName;
	private String cycleType;
	private DayOfWeek dayOfWeek;
	private int dayOfMonth;
	private LocalTime startTime;
	private LocalTime confirmTime;
	
	private DayOfWeek confirmWeekDay;
	private int confirmMonthDay;
	private String leader;
	private String manager;
	
	private LocalTime endTime;
	private Time billTime;
	private Time reconTime;
	private LocalTime readyTime;
	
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

	public String getServiceType() {
		return serviceType;
	}

	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public int getPriority() {
		return priority;
	}

	public void setPriority(int priority) {
		this.priority = priority;
	}

	public String getOldScanStatus() {
		return oldScanStatus;
	}

	public void setOldScanStatus(String oldScanStatus) {
		this.oldScanStatus = oldScanStatus;
	}


	public String getScanStatus() {
		return scanStatus;
	}

	public void setScanStatus(String scanStatus) {
		this.scanStatus = scanStatus;
	}

	public String getScanReason() {
		return scanReason;
	}

	public void setScanReason(String scanReason) {
		this.scanReason = scanReason;
	}

	public Date getLastRunTime() {
		return lastRunTime;
	}

	public void setLastRunTime(Date lastRunTime) {
		this.lastRunTime = lastRunTime;
	}

	public Date getNextRunTime() {
		return nextRunTime;
	}

	public void setNextRunTime(Date nextRunTime) {
		this.nextRunTime = nextRunTime;
	}

	public int getTransferFlag() {
		return transferFlag;
	}

	public void setTransferFlag(int transferFlag) {
		this.transferFlag = transferFlag;
	}

	public String getEmailTo() {
		return emailTo;
	}

	public void setEmailTo(String emailTo) {
		this.emailTo = emailTo;
	}

	public String getEmailCC() {
		return emailCC;
	}

	public void setEmailCC(String emailCC) {
		this.emailCC = emailCC;
	}

	public String getEmailBCC() {
		return emailBCC;
	}

	public void setEmailBCC(String emailBCC) {
		this.emailBCC = emailBCC;
	}

	public String getConfigName() {
		return configName;
	}

	public void setConfigName(String configName) {
		this.configName = configName;
	}

	public String getCycleType() {
		return cycleType;
	}

	public void setCycleType(String cycleType) {
		this.cycleType = cycleType;
	}

	public DayOfWeek getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(DayOfWeek dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

	public int getDayOfMonth() {
		return dayOfMonth;
	}

	public void setDayOfMonth(int dayOfMonth) {
		this.dayOfMonth = dayOfMonth;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime time) {
		this.startTime = time;
	}

	public LocalTime getConfirmTime() {
		return confirmTime;
	}

	public void setConfirmTime(LocalTime confirmTime) {
		this.confirmTime = confirmTime;
	}

	public DayOfWeek getConfirmWeekDay() {
		return confirmWeekDay;
	}

	public void setConfirmWeekDay(DayOfWeek confirmWeekDay) {
		this.confirmWeekDay = confirmWeekDay;
	}

	public int getConfirmMonthDay() {
		return confirmMonthDay;
	}

	public void setConfirmMonthDay(int confirmMonthDay) {
		this.confirmMonthDay = confirmMonthDay;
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


	public LocalTime getEndTime() {
		return endTime;
	}


	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}


	public Time getBillTime() {
		return billTime;
	}


	public void setBillTime(Time billTime) {
		this.billTime = billTime;
	}


	public Time getReconTime() {
		return reconTime;
	}


	public void setReconTime(Time reconTime) {
		this.reconTime = reconTime;
	}


	public LocalTime getReadyTime() {
		return readyTime;
	}


	public void setReadyTime(LocalTime readyTime) {
		this.readyTime = readyTime;
	}


	
	
	
	
}

package vn.paytech.entities;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;

public class ExecPaymentAuto {

	String requestId;
	String accountId;
	String partnerId;
	String prefix;
	String refer;
	String secret;
	int autoCharge = 0;
	String email;
	String type;
	String orderId;
	//
	String status;
	String oldStatus;
	String message;
	String reason;
	int mappingId = 0;
	int configId = 0;

	String products;
	int sendCount;
	long sendTime;
	String sendMail;

	String billStatus;
	Time billTime;
	int billCount;

	String reconStatus;
	Time reconTime;
	int reconCount;
	
	String typeSendMail;
	String leader;
	String manager;
	
	String contractId;
	ContractReg contractReg;
	ContractBillingJob contractBillingJob;
	List<ContractBillingJob> contractBillingJobs;
	
	LocalTime startTime;
	
	OrderPayment orderPayment;
	OrderBatch orderBatch;
	
	String batchType;
	LocalTime startBillTime;
	LocalTime startReconTime;
	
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
	private LocalTime confirmTime;
	
	private DayOfWeek confirmWeekDay;
	private int confirmMonthDay;
	
	private LocalTime endTime;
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

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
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

	public String getPrefix() {
		return prefix;
	}

	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}

	public String getRefer() {
		return refer;
	}

	public void setRefer(String refer) {
		this.refer = refer;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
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

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getProducts() {
		return products;
	}

	public void setProducts(String products) {
		this.products = products;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(String oldStatus) {
		this.oldStatus = oldStatus;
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

	public int getSendCount() {
		return sendCount;
	}

	public void setSendCount(int sendCount) {
		this.sendCount = sendCount;
	}

	public long getSendTime() {
		return sendTime;
	}

	public void setSendTime(long sendTime) {
		this.sendTime = sendTime;
	}

	public String getSendMail() {
		return sendMail;
	}

	public void setSendMail(String sendMail) {
		this.sendMail = sendMail;
	}

	public String getBillStatus() {
		return billStatus;
	}

	public void setBillStatus(String billStatus) {
		this.billStatus = billStatus;
	}

	public Time getBillTime() {
		return billTime;
	}

	public void setBillTime(Time billTime) {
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

	public Time getReconTime() {
		return reconTime;
	}

	public void setReconTime(Time reconTime) {
		this.reconTime = reconTime;
	}

	public int getReconCount() {
		return reconCount;
	}

	public void setReconCount(int reconCount) {
		this.reconCount = reconCount;
	}

	public String getTypeSendMail() {
		return typeSendMail;
	}

	public void setTypeSendMail(String typeSendMail) {
		this.typeSendMail = typeSendMail;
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

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public ContractReg getContractReg() {
		return contractReg;
	}

	public void setContractReg(ContractReg contractReg) {
		this.contractReg = contractReg;
	}

	public ContractBillingJob getContractBillingJob() {
		return contractBillingJob;
	}

	public void setContractBillingJob(ContractBillingJob contractBillingJob) {
		this.contractBillingJob = contractBillingJob;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public OrderPayment getOrderPayment() {
		return orderPayment;
	}

	public void setOrderPayment(OrderPayment orderPayment) {
		this.orderPayment = orderPayment;
	}

	public OrderBatch getOrderBatch() {
		return orderBatch;
	}

	public void setOrderBatch(OrderBatch orderBatch) {
		this.orderBatch = orderBatch;
	}

	public String getBatchType() {
		return batchType;
	}

	public void setBatchType(String batchType) {
		this.batchType = batchType;
	}

	public LocalTime getStartBillTime() {
		return startBillTime;
	}

	public void setStartBillTime(LocalTime startBillTime) {
		this.startBillTime = startBillTime;
	}

	public LocalTime getStartReconTime() {
		return startReconTime;
	}

	public void setStartReconTime(LocalTime startReconTime) {
		this.startReconTime = startReconTime;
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

	public LocalTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}

	public LocalTime getReadyTime() {
		return readyTime;
	}

	public void setReadyTime(LocalTime readyTime) {
		this.readyTime = readyTime;
	}

	public List<ContractBillingJob> getContractBillingJobs() {
		return contractBillingJobs;
	}

	public void setContractBillingJobs(List<ContractBillingJob> contractBillingJobs) {
		this.contractBillingJobs = contractBillingJobs;
	}
	
	
	

}

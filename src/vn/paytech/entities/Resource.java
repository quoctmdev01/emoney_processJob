package vn.paytech.entities;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;
import vn.paytech.commons.Suggest;

public class Resource {

	@Expose String 	resourceId;
	@Expose String	accountId;
	@Expose String 	entityId;
	@Expose String 	issuerId;
	@Expose String 	issuerName;
	@Expose String 	accountNumber;
	@Expose String 	accountName;
	@Expose String 	type;
	@Expose String 	methodId;
	@Expose String 	providerId;
	@Expose String 	secret;
	@Expose String 	expiredTime;
	@Expose int 	priority 		= 0;
	@Expose int 	active			= 1;
	@Expose String 	status			= Suggest.PENDING;
	@Expose String 	qrCode;
	
	@Expose String	mappingId;
	@Expose String	memo;
	@Expose String 	fullname;
	@Expose String 	email;
	@Expose String 	phoneNumber;
	@Expose String 	citizenId;
	@Expose String 	beginTime;
	@Expose int 	callBack		= 0;
	@Expose long 	amount			= 0;
	
	
	
	/**
	 * @return the resourceId
	 */
	public String getResourceId() {
		return resourceId;
	}




	/**
	 * @param resourceId the resourceId to set
	 */
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}




	/**
	 * @return the accountId
	 */
	public String getAccountId() {
		return accountId;
	}




	/**
	 * @param accountId the accountId to set
	 */
	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}




	/**
	 * @return the entityId
	 */
	public String getEntityId() {
		return entityId;
	}




	/**
	 * @param entityId the entityId to set
	 */
	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}




	/**
	 * @return the issuerId
	 */
	public String getIssuerId() {
		return issuerId;
	}




	/**
	 * @param issuerId the issuerId to set
	 */
	public void setIssuerId(String issuerId) {
		this.issuerId = issuerId;
	}




	/**
	 * @return the issuerName
	 */
	public String getIssuerName() {
		return issuerName;
	}




	/**
	 * @param issuerName the issuerName to set
	 */
	public void setIssuerName(String issuerName) {
		this.issuerName = issuerName;
	}




	/**
	 * @return the accountNumber
	 */
	public String getAccountNumber() {
		return accountNumber;
	}




	/**
	 * @param accountNumber the accountNumber to set
	 */
	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}




	/**
	 * @return the accountName
	 */
	public String getAccountName() {
		return accountName;
	}




	/**
	 * @param accountName the accountName to set
	 */
	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}




	/**
	 * @return the type
	 */
	public String getType() {
		return type;
	}




	/**
	 * @param type the type to set
	 */
	public void setType(String type) {
		this.type = type;
	}




	/**
	 * @return the methodId
	 */
	public String getMethodId() {
		return methodId;
	}




	/**
	 * @param methodId the methodId to set
	 */
	public void setMethodId(String methodId) {
		this.methodId = methodId;
	}




	/**
	 * @return the providerId
	 */
	public String getProviderId() {
		return providerId;
	}




	/**
	 * @param providerId the providerId to set
	 */
	public void setProviderId(String providerId) {
		this.providerId = providerId;
	}




	/**
	 * @return the secret
	 */
	public String getSecret() {
		return secret;
	}




	/**
	 * @param secret the secret to set
	 */
	public void setSecret(String secret) {
		this.secret = secret;
	}




	/**
	 * @return the expiredTime
	 */
	public String getExpiredTime() {
		return expiredTime;
	}




	/**
	 * @param expiredTime the expiredTime to set
	 */
	public void setExpiredTime(String expiredTime) {
		this.expiredTime = expiredTime;
	}




	/**
	 * @return the priority
	 */
	public int getPriority() {
		return priority;
	}




	/**
	 * @param priority the priority to set
	 */
	public void setPriority(int priority) {
		this.priority = priority;
	}




	/**
	 * @return the active
	 */
	public int getActive() {
		return active;
	}




	/**
	 * @param active the active to set
	 */
	public void setActive(int active) {
		this.active = active;
	}




	/**
	 * @return the status
	 */
	public String getStatus() {
		return status;
	}




	/**
	 * @param status the status to set
	 */
	public void setStatus(String status) {
		this.status = status;
	}




	/**
	 * @return the qrCode
	 */
	public String getQrCode() {
		return qrCode;
	}




	/**
	 * @param qrCode the qrCode to set
	 */
	public void setQrCode(String qrCode) {
		this.qrCode = qrCode;
	}




	/**
	 * @return the mappingId
	 */
	public String getMappingId() {
		return mappingId;
	}




	/**
	 * @param mappingId the mappingId to set
	 */
	public void setMappingId(String mappingId) {
		this.mappingId = mappingId;
	}




	/**
	 * @return the memo
	 */
	public String getMemo() {
		return memo;
	}




	/**
	 * @param memo the memo to set
	 */
	public void setMemo(String memo) {
		this.memo = memo;
	}




	/**
	 * @return the fullname
	 */
	public String getFullname() {
		return fullname;
	}




	/**
	 * @param fullname the fullname to set
	 */
	public void setFullname(String fullname) {
		this.fullname = fullname;
	}




	/**
	 * @return the email
	 */
	public String getEmail() {
		return email;
	}




	/**
	 * @param email the email to set
	 */
	public void setEmail(String email) {
		this.email = email;
	}




	/**
	 * @return the phoneNumber
	 */
	public String getPhoneNumber() {
		return phoneNumber;
	}




	/**
	 * @param phoneNumber the phoneNumber to set
	 */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}




	/**
	 * @return the citizenId
	 */
	public String getCitizenId() {
		return citizenId;
	}




	/**
	 * @param citizenId the citizenId to set
	 */
	public void setCitizenId(String citizenId) {
		this.citizenId = citizenId;
	}




	/**
	 * @return the beginTime
	 */
	public String getBeginTime() {
		return beginTime;
	}




	/**
	 * @param beginTime the beginTime to set
	 */
	public void setBeginTime(String beginTime) {
		this.beginTime = beginTime;
	}




	/**
	 * @return the callBack
	 */
	public int getCallBack() {
		return callBack;
	}




	/**
	 * @param callBack the callBack to set
	 */
	public void setCallBack(int callBack) {
		this.callBack = callBack;
	}


	/**
	 * @return the amount
	 */
	public long getAmount() {
		return amount;
	}




	/**
	 * @param amount the amount to set
	 */
	public void setAmount(long amount) {
		this.amount = amount;
	}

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
}

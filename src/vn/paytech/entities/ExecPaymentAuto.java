package vn.paytech.entities;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;


public class ExecPaymentAuto {

	String 	requestId;
	String 	accountId;
	String 	partnerId;
	String 	refer;
	String 	secret;
	int 	autoCharge = 0;
	String 	email;
	String 	type;
	//
	String	status;
	String 	oldStatus;
	String 	message;
	String 	reason;

	String 	products;
	
//	public String toJSON() {
//		String json = "";
//		try {
//			Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
//			json = gson.toJson(this);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return json;
//	}
	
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
	//

	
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
	
	
}

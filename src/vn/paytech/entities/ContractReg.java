/**
 * 
 */
package vn.paytech.entities;

import com.google.gson.Gson;

/**
 * @author Admin
 *
 */

public class ContractReg {
	
	private String followId;
	private String contractId;
	private String accountId;
	private String issuerId;
	private String productId;
	private int type;
	private String status;
	private int synData;
	private int regFlg;
	private String linkId;
	private String scanStatus;
	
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

	public String getFollowId() {
		return followId;
	}

	public void setFollowId(String followId) {
		this.followId = followId;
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

	public String getIssuerId() {
		return issuerId;
	}

	public void setIssuerId(String issuerId) {
		this.issuerId = issuerId;
	}
	
	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getSynData() {
		return synData;
	}

	public void setSynData(int synData) {
		this.synData = synData;
	}

	public int getRegFlg() {
		return regFlg;
	}

	public void setRegFlg(int regFlg) {
		this.regFlg = regFlg;
	}

	public String getLinkId() {
		return linkId;
	}

	public void setLinkId(String linkId) {
		this.linkId = linkId;
	}

	public String getScanStatus() {
		return scanStatus;
	}

	public void setScanStatus(String scanStatus) {
		this.scanStatus = scanStatus;
	}
	
	

}

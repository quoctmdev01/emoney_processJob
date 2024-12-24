package vn.paytech.entities;

import com.google.gson.Gson;

public class ExecContractReg {

	String status;
	ContractReg contractReg;
	String requestId;
	String linkId;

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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public ContractReg getContractReg() {
		return contractReg;
	}

	public void setContractReg(ContractReg contractReg) {
		this.contractReg = contractReg;
	}

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getLinkId() {
		return linkId;
	}

	public void setLinkId(String linkId) {
		this.linkId = linkId;
	}

}

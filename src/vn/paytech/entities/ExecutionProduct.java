package vn.paytech.entities;

public class ExecutionProduct {
	private String requestId;
	private String type;
	private String transactionId;
	private String status;

	public ExecutionProduct() {
		// TODO Auto-generated constructor stub
	}

	public ExecutionProduct(String requestId, String type, String transactionId, String status) {
		super();
		this.requestId = requestId;
		this.type = type;
		this.transactionId = transactionId;
		this.status = status;
	}

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}

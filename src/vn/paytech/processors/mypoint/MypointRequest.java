/**
 * 
 */
package vn.paytech.processors.mypoint;

import com.google.gson.Gson;

import vn.paytech.config.MainConfig;
import vn.paytech.entities.MyPointReward;

/**
 * @author Admin
 *
 */
public class MypointRequest {

	private String transaction_id;
	private String source;
	private String destination;
	private long amount;

	public MypointRequest() {
		super();
		// TODO Auto-generated constructor stub
	}

	public MypointRequest(MyPointReward reward) {
		this.transaction_id = reward.getTransactionId();
		this.source = MainConfig.SOURCE;
		this.destination = reward.getTarget();
		this.amount = reward.getAmount();
	}

	public String getTransaction_id() {
		return transaction_id;
	}

	public void setTransaction_id(String transaction_id) {
		this.transaction_id = transaction_id;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public long getAmount() {
		return amount;
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}
	
	public String toString() {
		Gson gson = new Gson();
		return gson.toJson(this);
	}

}

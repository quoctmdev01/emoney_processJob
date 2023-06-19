/**
 * 
 */
package vn.paytech.entities;

import com.google.gson.Gson;

/**
 * @author Admin
 *
 */
public class Execution {

	ExecutionPayment executionPayment;
	Resource resource;

	/**
	 * @return the executionPayment
	 */
	public ExecutionPayment getExecutionPayment() {
		return executionPayment;
	}

	/**
	 * @param executionPayment the executionPayment to set
	 */
	public void setExecutionPayment(ExecutionPayment executionPayment) {
		this.executionPayment = executionPayment;
	}

	/**
	 * @return the resource
	 */
	public Resource getResource() {
		return resource;
	}

	/**
	 * @param resource the resource to set
	 */
	public void setResource(Resource resource) {
		this.resource = resource;
	}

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

}

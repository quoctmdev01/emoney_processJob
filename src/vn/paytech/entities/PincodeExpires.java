/**
 * 
 */
package vn.paytech.entities;

import java.util.Date;

import com.google.gson.Gson;

/**
 * @author Admin
 *
 */

public class PincodeExpires {
	
	private String transactionId;
	private Date expTime;
	private String status;
	private int loaSpace;
	private String loaTime;
	private String createTime;
	private String updateTime;
	private String 	referenceId;
	private int reload;
	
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

	/**
	 * @return the transactionId
	 */
	public String getTransactionId() {
		return transactionId;
	}

	/**
	 * @param transactionId the transactionId to set
	 */
	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	/**
	 * @return the expTime
	 */
	public Date getExpTime() {
		return expTime;
	}

	/**
	 * @param expTime the expTime to set
	 */
	public void setExpTime(Date expTime) {
		this.expTime = expTime;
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
	 * @return the loaSpace
	 */
	public int getLoaSpace() {
		return loaSpace;
	}

	/**
	 * @param loaSpace the loaSpace to set
	 */
	public void setLoaSpace(int loaSpace) {
		this.loaSpace = loaSpace;
	}

	/**
	 * @return the loaTime
	 */
	public String getLoaTime() {
		return loaTime;
	}

	/**
	 * @param loaTime the loaTime to set
	 */
	public void setLoaTime(String loaTime) {
		this.loaTime = loaTime;
	}

	/**
	 * @return the createTime
	 */
	public String getCreateTime() {
		return createTime;
	}

	/**
	 * @param createTime the createTime to set
	 */
	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	/**
	 * @return the updateTime
	 */
	public String getUpdateTime() {
		return updateTime;
	}

	/**
	 * @param updateTime the updateTime to set
	 */
	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	/**
	 * @return the referenceId
	 */
	public String getReferenceId() {
		return referenceId;
	}

	/**
	 * @param referenceId the referenceId to set
	 */
	public void setReferenceId(String referenceId) {
		this.referenceId = referenceId;
	}

	/**
	 * @return the reload
	 */
	public int getReload() {
		return reload;
	}

	/**
	 * @param reload the reload to set
	 */
	public void setReload(int reload) {
		this.reload = reload;
	}

}

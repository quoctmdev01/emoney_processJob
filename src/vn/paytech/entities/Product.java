/**
 * 
 */
package vn.paytech.entities;

import com.google.gson.Gson;

/**
 * @author Admin
 *
 */

public class Product {
    
    private String productId;
    private String target;
    private long amount;
    private int quantity;
    private String issuerId;
    private String type;
    
    
    
    public Product() {
	}

	// Constructor đầy đủ
    public Product(String productId, String target, long amount, int quantity) {
        this.productId = productId;
        this.target = target;
        this.amount = amount;
        this.quantity = quantity;
    }
    
    // Chuyển đổi đối tượng sang JSON
    public String toJSON() {
        Gson gson = new Gson();
        return gson.toJson(this);  // Không cần bọc trong try-catch vì toJson ít khi ném ngoại lệ
    }

    // Các getter và setter
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

	public String getIssuerId() {
		return issuerId;
	}

	public void setIssuerId(String issuerId) {
		this.issuerId = issuerId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
    
}


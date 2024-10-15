package vn.paytech.entities;

import com.google.gson.annotations.Expose;

import vn.paytech.commons.Suggest;
import vn.paytech.dao.AccountDAO;

public class Account {

	@Expose String	accountId;
	@Expose String 	entityId;
	@Expose String 	username;
	@Expose String 	fullname;
	@Expose String 	email;
	@Expose String 	phoneNumber;
	@Expose String 	address;
	@Expose int		active				=	0;
	@Expose String 	type;
	@Expose String 	leader;
	@Expose String 	manager;
	@Expose String 	verify;
	@Expose String 	partnerId;
	@Expose String 	description;
	@Expose int 	wrongPassword 		= 	0;
	@Expose String 	level				=	"CASHIER";
	
	@Expose String password;
	@Expose String secret;
	@Expose int changePassword;
	@Expose long balance;

	public static String checkAccountId(String accountId) {

		Account account = AccountDAO.getAccount(accountId);
		//
		if (account == null)
			return Suggest.ACCOUNT_NOT_EXIST;
		else if (account.getActive() != 1)
			return Suggest.ACCOUNT_LOCKED;
		else
			return Suggest.SUCCESS;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getFullname() {
		return fullname;
	}

	public void setFullname(String fullname) {
		this.fullname = fullname;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public int getActive() {
		return active;
	}

	public void setActive(int active) {
		this.active = active;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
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

	public String getVerify() {
		return verify;
	}

	public void setVerify(String verify) {
		this.verify = verify;
	}

	public String getPartnerId() {
		return partnerId;
	}

	public void setPartnerId(String partnerId) {
		this.partnerId = partnerId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getWrongPassword() {
		return wrongPassword;
	}

	public void setWrongPassword(int wrongPassword) {
		this.wrongPassword = wrongPassword;
	}

	public String getEntityId() {
		return entityId;
	}

	public void setEntityId(String entityId) {
		this.entityId = entityId;
	}

	public String getLevel() {
		return level;
	}

	public void setLevel(String level) {
		this.level = level;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}
	
	public int getChangePassword() {
		return changePassword;
	}

	public void setChangePassword(int changePassword) {
		this.changePassword = changePassword;
	}

	public long getBalance() {
		return balance;
	}

	public void setBalance(long balance) {
		this.balance = balance;
	}
	
}

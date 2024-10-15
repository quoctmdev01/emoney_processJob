package vn.paytech.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Hashtable;
import java.util.Timer;
import java.util.TimerTask;

import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.Account;
import vn.paytech.utilities.FileLogger;

public class AccountDAO extends BaseDAO{
	
	protected static Hashtable<String, Account> ACCOUNTS = new Hashtable<String, Account>();
	private static AccountDAO _shareInstance = null;

	public static AccountDAO shareInstance() {
		if (_shareInstance == null) {
			new AccountDAO();
			new Timer("AccountLoader", true).schedule(new TimerTask() {
				@Override
				public void run() {					
					// System.out.println("--------------------------------------");
					// System.out.println(">> Reload Partner ...");
					loadAccounts();
					// * big data must change accountLoader
				}
			}, MainConfig.TIME_RELOAD_ACCOUNTS * 1000, MainConfig.TIME_RELOAD_ACCOUNTS * 1000);
		}
		return _shareInstance;
	}

	public AccountDAO() {
		_shareInstance = this;
		loadAccounts();
	}

	protected static void loadAccounts() {
		
		Hashtable<String, Account> temp = new Hashtable<String, Account>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM TBL_ACCOUNTS A LEFT JOIN TBL_BALANCES B ON A.ACCOUNT_ID = B.ACCOUNT_ID";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					Account account = new Account();
					//
					account.setAccountId(rs.getString("ACCOUNT_ID"));
					account.setEntityId(rs.getString("ENTITY_ID"));
					account.setUsername(rs.getString("USERNAME"));
					account.setActive(rs.getInt("ACTIVE"));
					account.setType(rs.getString("TYPE"));
					account.setPartnerId(rs.getString("PARTNER_ID"));
					account.setLeader(rs.getString("LEADER"));
					account.setManager(rs.getString("MANAGER"));
					account.setEmail(rs.getString("EMAIL"));
					account.setFullname(rs.getString("FULLNAME"));
					account.setAddress(rs.getString("ADDRESS"));
					account.setBalance(rs.getLong("BALANCE"));
					//
					temp.put(account.getAccountId(), account);
				} catch (Exception e) {
					e.printStackTrace();
					FileLogger.log(e, LogType.ERROR);
				}
			}
			if(temp.size() > 0) ACCOUNTS =	temp;
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
	}
	
	public static Account getAccount(String accountId) {
		
		if(ACCOUNTS.containsKey(accountId))
			return ACCOUNTS.get(accountId);
		else return null;
	}
	
	static {
		AccountDAO.shareInstance();
	}
}

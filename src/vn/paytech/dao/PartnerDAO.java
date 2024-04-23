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
import vn.paytech.entities.Partner;
import vn.paytech.utilities.FileLogger;

public class PartnerDAO extends BaseDAO{
	
	protected static Hashtable<String, Partner> PARTNERS = new Hashtable<String, Partner>();
	private static PartnerDAO _shareInstance = null;

	public static PartnerDAO shareInstance() {
		if (_shareInstance == null) {
			new PartnerDAO();
			new Timer("PartnerLoader", true).schedule(new TimerTask() {
				@Override
				public void run() {					
					// System.out.println("--------------------------------------");
					// System.out.println(">> Reload Partner ...");
					loadPartners();
					// * big data must change PartnerLoader
				}
			}, MainConfig.TIME_RELOAD_CONFIG * 1000, MainConfig.TIME_RELOAD_CONFIG * 1000);
		}
		return _shareInstance;
	}

	public PartnerDAO() {
		_shareInstance = this;
		loadPartners();
	}

	protected static void loadPartners() {
		
		Hashtable<String, Partner> temp = new Hashtable<String, Partner>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String sql = "SELECT * FROM TBL_PARTNERS";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					Partner partner = new Partner();
					//
					partner.setPartnerId(rs.getString("PARTNER_ID"));
					partner.setType(rs.getString("TYPE"));
					partner.setActive(rs.getInt("ACTIVE"));
					try {
						partner.setPrefix(rs.getString("PREFIX"));
					} catch (Exception e) {
					}
					if(partner.getPrefix() == null) partner.setPrefix("");
					//
					partner.setSecret(rs.getString("SECRET"));
					
					try {
						partner.setPrivateKeyIpn(rs.getString("PRIVATE_KEY_IPN"));
					} catch (Exception e) {}
					try {
						partner.setUrlIpn(rs.getString("URL_IPN"));
					} catch (Exception e) {}
					
					temp.put(partner.getPartnerId(), partner);
				} catch (Exception e) {
					e.printStackTrace();
					FileLogger.log(e, LogType.ERROR);
				}
			}
			if(temp.size() > 0) PARTNERS =	temp;
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
	}
	
	public static Partner getPartner(String partnerId) {
		
		if(PARTNERS.containsKey(partnerId))
			return PARTNERS.get(partnerId);
		else return null;
	}
	
	public static void main(String[] args) {
		try {
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	static {
		PartnerDAO.shareInstance();
	}
}

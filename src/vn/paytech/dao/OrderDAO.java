package vn.paytech.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.Order;
import vn.paytech.utilities.FileLogger;

public class OrderDAO extends BaseDAO {
	
	public static Order getOrder(String orderId) {
		
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		
		Order order	=	new Order();
		order.setStatus(Suggest.SYSTEM_BUSY);
		try {
			String sql = "SELECT * FROM TBL_ORDERS WHERE ORDER_ID = '"+orderId+"'";
			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			if (rs.next()){				
				order.setOrderId(orderId);
				try {
					order.setRefer(rs.getString("REFER"));
				} catch (Exception e) {
				}
				try {
					order.setEmail(rs.getString("EMAIL"));
				} catch (Exception e) {
				}
				order.setAccountId(rs.getString("ACCOUNT_ID"));
				order.setLeader(rs.getString("LEADER"));
				order.setManager(rs.getString("MANAGER"));
				order.setPartnerId(rs.getString("PARTNER_ID"));
				order.setTemplateId(rs.getInt("TEMPLATE_ID"));
				//
				order.setTotalCount(rs.getInt("TOTAL_COUNT"));
				order.setQueryCount(rs.getInt("QUERY_COUNT"));
				order.setRemainCount(rs.getInt("REMAIN_COUNT"));
				//
				order.setTotalAmount(rs.getLong("TOTAL_AMOUNT"));
				order.setQueryAmount(rs.getLong("QUERY_AMOUNT"));
				order.setPaymentAmount(rs.getLong("PAYMENT_AMOUNT"));
				order.setPaymentFee(rs.getLong("PAYMENT_FEE"));
				//
				order.setAutoCharge(rs.getInt("AUTO_CHARGE"));
				//
				order.setPriority(rs.getInt("PRIORITY"));
				//
				order.setStatus(rs.getString("STATUS"));
				order.setMessage(rs.getString("MESSAGE"));
				order.setReason(rs.getString("REASON"));
			}
			else
				order.setStatus(Suggest.ORDER_ID_WRONG);
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return order;
	}

}

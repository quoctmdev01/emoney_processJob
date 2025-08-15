package vn.paytech.utilities;

import java.sql.SQLException;

import vn.paytech.commons.LogType;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.OrderPayment;

public class Helper {
	
	public static void logFailStep(String step, String... ctx) {
	    String msg = "[DB-STEP-FAIL] step=" + step + " | " + String.join(" | ", ctx);
	    System.err.println(msg);
	    try { FileLogger.log(msg, LogType.ERROR); } catch (Exception ignore) {}
	}

	public static void logSqlException(String step, SQLException e, ExecPaymentAuto exec) {
	    StringBuilder sb = new StringBuilder();
	    sb.append("[DB-ERROR] step=").append(step)
	      .append(" | sqlState=").append(e.getSQLState())
	      .append(" | errorCode=").append(e.getErrorCode())
	      .append(" | message=").append(e.getMessage());

	    // bối cảnh tối thiểu để truy vết
	    try {
	        OrderBatch ob = exec.getOrderBatch();
	        OrderPayment op = exec.getOrderPayment();
	        sb.append(" | ctx{batchId=").append(ob != null ? ob.getBatchId() : "null")
	          .append(", orderId=").append(op != null ? op.getOrderId() : "null")
	          .append(", accountId=").append(op != null ? op.getAccountId() : "null")
	          .append("}");
	    } catch (Exception ignore) {}

	    System.err.println(sb.toString());
	    try { FileLogger.log(sb.toString(), LogType.ERROR); } catch (Exception ignore) {}

	    // nếu là BatchUpdateException → log thêm updateCounts
	    if (e instanceof java.sql.BatchUpdateException) {
	        int[] counts = ((java.sql.BatchUpdateException) e).getUpdateCounts();
	        String cnt = java.util.Arrays.toString(counts);
	        String line = "[DB-ERROR] step=" + step + " | batchUpdateCounts=" + cnt;
	        System.err.println(line);
	        try { FileLogger.log(line, LogType.ERROR); } catch (Exception ignore2) {}
	    }
	}

	public static void logGenericException(String step, Exception e, ExecPaymentAuto exec) {
	    String msg = "[APP-ERROR] step=" + step + " | message=" + e.getMessage();
	    System.err.println(msg);
	    try { 
	        FileLogger.log(msg, LogType.ERROR);
	        FileLogger.log(e.getStackTrace(), LogType.ERROR);
	    } catch (Exception ignore) {}
	}

}

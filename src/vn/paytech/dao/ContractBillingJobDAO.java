/**
 * 
 */
package vn.paytech.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.database.mysql.BaseDAO;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.OrderBatch;
import vn.paytech.entities.OrderPayment;
import vn.paytech.utilities.DateTimeTool;
import vn.paytech.utilities.FileLogger;
import vn.paytech.utilities.Helper;

/**
 * 
 */
public class ContractBillingJobDAO extends BaseDAO {

	public static String insert(ContractBillingJob contractBillingJob) {

		Connection conn = null;
		PreparedStatement insertStmt = null;
	    PreparedStatement updateStmt = null;
		String result = Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if (conn == null)
				return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);

			 // Định nghĩa các câu lệnh SQL với placeholder '?'
		    String insertSql = "INSERT INTO TBL_CONTRACT_BILLING_JOBS (BILL_ID, CONTRACT_ID, ACCOUNT_ID, BILLING_CYCLE, STATUS, REASON) VALUES (?, ?, ?, ?, ?, ?)";
		  //  String updateSql = "UPDATE TBL_TEMPLATE_MAPPINGS SET SCAN_STATUS = 'PRC', SCAN_REASON = 'Đang xử lý', LAST_RUN_TIME = NOW() WHERE ID = ?";
			

		    // Bắt đầu transaction
		    conn.setAutoCommit(false);

	        // 1. Chuẩn bị và thực thi câu lệnh INSERT
	        insertStmt = conn.prepareStatement(insertSql);
	        insertStmt.setString(1, contractBillingJob.getBillId());
	        insertStmt.setString(2, contractBillingJob.getContractId());
	        insertStmt.setString(3, contractBillingJob.getAccountId());
	        insertStmt.setString(4, contractBillingJob.getBillingCycle());
	        insertStmt.setString(5, contractBillingJob.getStatus());
	        insertStmt.setString(6, contractBillingJob.getReason());
	        int insertCount = insertStmt.executeUpdate();

	        // 2. Chuẩn bị và thực thi câu lệnh UPDATE
	        //updateStmt = conn.prepareStatement(updateSql);
	        // Giả sử mappingId là kiểu int
	        //updateStmt.setInt(1, contractBillingJob.getMappingId()); 
	       // int updateCount = updateStmt.executeUpdate();

	        // 3. Commit hoặc Rollback
	        if (insertCount > 0 ) {
	            conn.commit();
	            result = Suggest.SUCCESS;
	        } else {
	            // Nếu một trong hai câu lệnh không thành công, rollback lại
	            conn.rollback();
	            result = Suggest.FAIL;
	        }
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			if (e.getMessage().contains("Duplicate entry"))
				result = Suggest.ORDER_ID_OR_TRANSACTION_ID_DUPLICATED;
			else
				result = Suggest.PENDING;
			try {
				if (conn != null)
					conn.rollback();
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			try {
				if (insertStmt != null)
					insertStmt.close();
				if (updateStmt != null)
					updateStmt.close();
				if (conn != null)
					conn.close();
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e.getStackTrace(), LogType.ERROR);
			}
		}
		return result;
	}
	
	
	public static ArrayList<ContractBillingJob> getContractBillingJobs(String status) {
		
		ArrayList<ContractBillingJob> contractBillingJobs = new ArrayList<ContractBillingJob>();
		Connection conn = null;
		Statement command = null;
		ResultSet rs = null;
		try {
			String replace_status = "", replace_count = "";
			if(status.equalsIgnoreCase("REQ")) {
				replace_status 	= "STATUS = 'REQ'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REQ_BILLING_JOB;
			}
			else if(status.equalsIgnoreCase("NEW")) {
				replace_status 	= "STATUS = 'NEW'";
				replace_count 	= "RELOAD_COUNT <= " + MainConfig.LIMIT_NUMBER_REQ_BILLING_JOB;
			}
			
			String sql = "SELECT * FROM TBL_CONTRACT_BILLING_JOBS WHERE "+replace_status+" AND "+replace_count+" AND RELOAD_TIME <= DATE_SUB(current_timestamp, INTERVAL "+MainConfig.TIME_DELAY_ORDER_PAYMENT+" SECOND) ORDER BY RELOAD_TIME ASC LIMIT " + MainConfig.MAX_BILLING_JOB_LOAD;

			System.out.println(">> SQL: " + sql);

			conn = getConnection();
			command = conn.prepareStatement(sql);
			rs = command.executeQuery(sql);
			while (rs.next()) {
				try {
					ContractBillingJob contractBillingJob	=	new ContractBillingJob();
					//
					contractBillingJob.setBillId(rs.getString("BILL_ID"));
					contractBillingJob.setContractId(rs.getString("CONTRACT_ID"));
					contractBillingJob.setAccountId(rs.getString("ACCOUNT_ID"));
				    contractBillingJob.setBillingCycle(rs.getString("BILLING_CYCLE"));
				    contractBillingJob.setStatus(rs.getString("STATUS"));
				    contractBillingJob.setReason(rs.getString("REASON"));
				    

					//
				    contractBillingJobs.add(contractBillingJob);
				} catch (Exception e) {
					e.printStackTrace();
					FileLogger.log(e, LogType.ERROR);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);
		} finally {
			releaseConnection(conn, command, rs);	
		}
		return contractBillingJobs;
	}
	
	public static String updateStatusAndReloadTime(ContractBillingJob contractBillingJob) {

		Connection conn = null;
	    PreparedStatement updateStmt = null;
		String result = Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if (conn == null)
				return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);

			 // Định nghĩa các câu lệnh SQL với placeholder '?'
		    String updateSql = "UPDATE TBL_CONTRACT_BILLING_JOBS SET RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = now() WHERE BILL_ID = ? AND STATUS =?";

		    // Bắt đầu transaction
		    conn.setAutoCommit(false);

	        // 2. Chuẩn bị và thực thi câu lệnh UPDATE
	        updateStmt = conn.prepareStatement(updateSql);
	        // Giả sử mappingId là kiểu int
	        updateStmt.setString(1, contractBillingJob.getBillId());
	        updateStmt.setString(2, contractBillingJob.getStatus());
	        int updateCount = updateStmt.executeUpdate();

	        // 3. Commit hoặc Rollback
	        if (updateCount > 0) {
	            conn.commit();
	            result = Suggest.SUCCESS;
	        } else {
	            // Nếu một trong hai câu lệnh không thành công, rollback lại
	            conn.rollback();
	            result = Suggest.FAIL;
	        }
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			if (e.getMessage().contains("Duplicate entry"))
				result = Suggest.ORDER_ID_OR_TRANSACTION_ID_DUPLICATED;
			else
				result = Suggest.PENDING;
			try {
				if (conn != null)
					conn.rollback();
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			try {
				if (updateStmt != null)
					updateStmt.close();
				if (conn != null)
					conn.close();
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e.getStackTrace(), LogType.ERROR);
			}
		}
		return result;
	}
	
	public static String updateBillingJob(ContractBillingJob exec) {

		Connection conn = null;
		CallableStatement proc = null;
		String result	=	Suggest.SYSTEM_BUSY;
		try {
			conn = getConnection();
			if(conn == null) return Suggest.SYSTEM_BUSY;
			conn.setAutoCommit(false);
			Statement stmt = conn.createStatement();
			//
			if(exec.getStatus().equalsIgnoreCase("SUC") || exec.getStatus().equalsIgnoreCase("REJ") || exec.getStatus().equalsIgnoreCase("FAI")) {

				stmt.addBatch("UPDATE TBL_CONTRACT_BILLING_JOBS SET AMOUNT ="+exec.getAmount()+", STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE BILL_ID = '"+exec.getBillId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
				if (exec.getStatus().equalsIgnoreCase("REJ") || exec.getStatus().equalsIgnoreCase("FAI")) 
					stmt.addBatch("UPDATE TBL_CONTRACT_REGS SET SCAN_STATUS = 'SUC', UPDATED_TIME = NOW() WHERE ACCOUNT_ID  = '"+exec.getAccountId()+"' AND CONTRACT_ID = '"+exec.getContractId()+"' AND SCAN_STATUS = 'PRC'");
			}
			else if(exec.getStatus().equalsIgnoreCase("REA")) {

				stmt.addBatch("UPDATE TBL_CONTRACT_BILLING_JOBS SET AMOUNT ="+exec.getAmount()+", STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = 0, UPDATED_TIME = NOW() WHERE BILL_ID = '"+exec.getBillId()+"' AND STATUS = '"+exec.getOldStatus()+"'");
			}
			else {

				stmt.addBatch("UPDATE TBL_CONTRACT_BILLING_JOBS SET STATUS = '"+exec.getStatus()+"', REASON = '"+exec.getReason()+"', RELOAD_COUNT = RELOAD_COUNT + 1, RELOAD_TIME = NOW() WHERE BILL_ID = '"+exec.getBillId()+"' AND STATUS = '"+exec.getOldStatus()+"'");

			}			

			//
			int[] count = stmt.executeBatch();
			boolean execute	= true;
			for (int i = 0; i < count.length; i++) {
				if(count[i] <= 0) {execute = false; break;}
			}
			if(!execute){
				conn.rollback();
				result = Suggest.FAIL;
			}
			else{
				conn.commit();
				result	=	Suggest.SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.ERROR);
			try {
				if(conn != null) conn.rollback();
			} catch (Exception e2) {
				e2.printStackTrace();
				FileLogger.log(e2.getStackTrace(), LogType.ERROR);
			}
		} finally {
			releaseConnection(conn, proc, null);
		}
		return result;
	}
	
	 /**
     * Tạo một nhóm đơn hàng cho một tài khoản cụ thể theo quy tắc nghiệp vụ.
     * 1. Lấy tất cả các job hợp lệ (STATUS='REA', ORDER_ID=NULL), sắp xếp theo độ ưu tiên.
     * 2. Ưu tiên gom các job vào nhóm cho đến khi tổng tiền gần đạt `maxAmount`.
     * 3. Dừng lại nếu nhóm đã đạt `maxCount` hoặc nếu thêm job tiếp theo sẽ vượt `maxAmount`.
     *
     * @param accountId       Tài khoản cần gom đơn.
     * @param maxAmount       Ngưỡng tổng tiền tối đa (ví dụ: 2,000,000,000).
     * @param maxCount        Ngưỡng tổng số lượng job tối đa (ví dụ: 1000).
     * @return Một danh sách các job đã được gom thành một nhóm.
     */
    public static ArrayList<ContractBillingJob> createOrderGroup_V1(String accountId, long maxAmount, int maxCount) {

        ArrayList<ContractBillingJob> allReadyJobs = new ArrayList<>();
        
        String sql = "SELECT * FROM TBL_CONTRACT_BILLING_JOBS " +
                     "WHERE ACCOUNT_ID = ? AND STATUS = 'REA' AND ORDER_ID IS NULL AND IS_GROUPED = 0 " +
                     "ORDER BY  CREATED_TIME ASC LIMIT 1500";

        System.out.println("Bắt đầu lấy dữ liệu job cho tài khoản: " + accountId);

        try (Connection conn = getConnection();
             PreparedStatement command = conn.prepareStatement(sql)) {

            command.setString(1, accountId);
            try (ResultSet rs = command.executeQuery()) {
                while (rs.next()) {
                    allReadyJobs.add(mapResultSetToJob(rs));
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi nghiêm trọng khi truy vấn dữ liệu job: " + e.getMessage());
            e.printStackTrace();
            // Trả về danh sách rỗng để tiến trình mẹ không bị lỗi
            return new ArrayList<>();
        }

        System.out.println("Đã tìm thấy " + allReadyJobs.size() + " job tiềm năng.");

        // ÁP DỤNG LOGIC GOM ĐƠN TUẦN TỰ TRONG JAVA
        if (allReadyJobs.isEmpty()) {
            return allReadyJobs; // Không có gì để gom, trả về danh sách rỗng.
        }

        ArrayList<ContractBillingJob> groupedJobs = new ArrayList<>();
        long currentTotalAmount = 0L;

        System.out.println("Bắt đầu gom đơn với ngưỡng tiền: " + maxAmount + ", ngưỡng số lượng: " + maxCount);

        for (ContractBillingJob job : allReadyJobs) {
            // -- Kiểm tra điều kiện dừng TRƯỚC KHI thêm job mới --

            // Điều kiện dừng 1 (Số lượng): Nếu nhóm đã đủ số lượng tối đa.
            if (groupedJobs.size() >= maxCount) {
                System.out.println("LOGIC: Dừng vì đã đạt giới hạn số lượng (" + groupedJobs.size() + ").");
                break;
            }

            // Điều kiện dừng 2 (Số tiền - ƯU TIÊN): Nếu thêm job này sẽ vượt ngưỡng tiền.
            if (currentTotalAmount + job.getAmount() > maxAmount) {
                System.out.println("LOGIC: Dừng vì job tiếp theo (Amount: " + job.getAmount() + ") sẽ làm tổng tiền vượt ngưỡng " + maxAmount);
                // Bỏ qua job này và tiếp tục tìm các job nhỏ hơn có thể vừa vặn
                continue; 
            }

            // Nếu không vướng điều kiện nào, thêm job vào nhóm
            groupedJobs.add(job);
            currentTotalAmount += job.getAmount();
        }

        System.out.println("GOM ĐƠN HOÀN THÀNH. Kết quả: " + groupedJobs.size() + " jobs, Tổng tiền: " + currentTotalAmount);
        return groupedJobs;
    }
    
    /**
     * Tạo một nhóm đơn hàng cho một tài khoản cụ thể theo quy tắc nghiệp vụ:
     * – Ưu tiên ngưỡng tổng tiền (maxAmount) trước.
     * – Nếu chưa đạt ngưỡng tiền và chưa phải cron cuối ngày, sẽ dừng mà không gom.
     * – Nếu chưa đạt ngưỡng tiền nhưng đã chạy cron cuối ngày (isForceGroup = true), gom hết.
     * – Nếu vẫn chưa đủ tiền thì tiếp tục gom đến khi đạt ngưỡng số lượng (maxCount).
     *
     * @param accountId    Tài khoản cần gom đơn.
     * @param maxAmount    Ngưỡng tổng tiền tối đa (ví dụ: 2_000_000_000).
     * @param maxCount     Ngưỡng tổng số lượng job tối đa (ví dụ: 1000).
     * @param isForceGroup Nếu true: cron cuối ngày, sẽ gom tất cả dù chưa đạt ngưỡng amount/count.
     * @return Danh sách các job đã được gom thành một nhóm.
     */
    public static List<ContractBillingJob> createOrderGroup(
    		String accountId,
    		long maxAmount,
    		int maxCount,
    		boolean isForceGroup
    		) {
    	List<ContractBillingJob> allReadyJobs = new ArrayList<>();

    	// 1) Lấy tất cả job READY chưa gom
    	String sql = "SELECT * FROM TBL_CONTRACT_BILLING_JOBS " +
    			"WHERE ACCOUNT_ID = ? AND STATUS = 'SUC' AND (ORDER_ID IS NULL OR ORDER_ID = '') AND IS_GROUPED = 0 " +
    			"ORDER BY CREATED_TIME ASC";

    	try (Connection conn = getConnection();
    			PreparedStatement ps = conn.prepareStatement(sql)) {
    		ps.setString(1, accountId);
    		try (ResultSet rs = ps.executeQuery()) {
    			while (rs.next()) {
    				allReadyJobs.add(mapResultSetToJob(rs));
    			}
    		}
    	} catch (SQLException ex) {
    		System.err.println("Lỗi khi truy vấn job: " + ex.getMessage());
    		return Collections.emptyList();
    	}

    	if (allReadyJobs.isEmpty()) {
    		System.out.println("Không có job để gom cho account " + accountId);
    		return allReadyJobs;
    	}

    	// 2) Tính tổng tiền tất cả job để kiểm tra điều kiện gom
    	long totalAmount = allReadyJobs.stream()
    			.mapToLong(ContractBillingJob::getAmount)
    			.sum();
    	boolean enoughToGroup = totalAmount >= maxAmount || allReadyJobs.size() >= maxCount;
    	if (!enoughToGroup && !isForceGroup) {
    		// Chưa đủ điều kiện amount/count và không phải cron cuối ngày → không gom
    		System.out.println("Chưa đủ điều kiện gom (amount=" + totalAmount +", count=" + allReadyJobs.size() + ")");
    		return Collections.emptyList();
    	}

    	// 3) Bắt đầu gom theo ưu tiên amount trước, sau đó count
    	List<ContractBillingJob> groupedJobs = new ArrayList<>();
    	long currentTotal = 0L;

    	for (ContractBillingJob job : allReadyJobs) {
    		// Nếu không cưỡng bức và đã đạt ngưỡng amount → dừng
    		if (!isForceGroup && currentTotal >= maxAmount) {
    			System.out.println("Dừng gom vì đạt ngưỡng amount: " + currentTotal);
    			break;
    		}
    		// Nếu không cưỡng bức, chưa đạt amount nhưng đã đạt count → dừng
    		if (!isForceGroup && groupedJobs.size() >= maxCount) {
    			System.out.println("Dừng gom vì đạt ngưỡng count: " + groupedJobs.size());
    			break;
    		}
    		// Thêm job
    		groupedJobs.add(job);
    		currentTotal += job.getAmount();
    	}

    	System.out.println("Gom hoàn thành: " + groupedJobs.size() +" jobs, Tổng tiền=" + currentTotal);
    	return groupedJobs;
    }

    /**
     * Hàm helper private để map một dòng ResultSet sang đối tượng ContractBillingJob.
     */
    private static ContractBillingJob mapResultSetToJob(ResultSet rs) throws SQLException {
        ContractBillingJob job = new ContractBillingJob();
        job.setBillId(rs.getString("BILL_ID"));
        job.setContractId(rs.getString("CONTRACT_ID"));
        job.setAccountId(rs.getString("ACCOUNT_ID"));
        job.setBillingCycle(rs.getString("BILLING_CYCLE"));
        job.setAmount(rs.getLong("AMOUNT"));
        job.setStatus(rs.getString("STATUS"));
        job.setReason(rs.getString("REASON"));
        job.setReloadCount(rs.getInt("RELOAD_COUNT"));
        job.setReloadTime(rs.getTimestamp("RELOAD_TIME"));
        job.setPrevOrderId(rs.getString("PREV_ORDER_ID"));
        job.setOrderId(rs.getString("ORDER_ID"));
        job.setIsGrouped(rs.getInt("IS_GROUPED"));
        job.setCreatedTime(rs.getTimestamp("CREATED_TIME"));
        job.setUpdatedTime(rs.getTimestamp("UPDATED_TIME"));
        // Giả sử có cột PRIORITY trong bảng
        // job.setPriority(rs.getInt("PRIORITY")); 
        return job;
    }
    
    public static String updateOrderId(List<ContractBillingJob> contractBillingJobs, String orderId) {

    	if (contractBillingJobs == null || contractBillingJobs.isEmpty()) {
    		return Suggest.SUCCESS; 
    	}

    	String sql = "UPDATE TBL_CONTRACT_BILLING_JOBS " +
    			"SET ORDER_ID = ?, IS_GROUPED = 1, UPDATED_TIME = NOW() " +
    			"WHERE BILL_ID = ?";

    	Connection conn = null; // Khai báo ngoài khối try để có thể rollback trong catch
    	String result;

    	try {
    		conn = getConnection();
    		// Bắt đầu transaction
    		conn.setAutoCommit(false);

    		try (PreparedStatement command = conn.prepareStatement(sql)) {
    			for (ContractBillingJob job : contractBillingJobs) {
    				command.setString(1, orderId);
    				command.setString(2, job.getBillId());
    				command.addBatch();
    			}

    			// 1. Thực thi toàn bộ batch
    			command.executeBatch();

    			// 2. Nếu không có lỗi nào được ném ra, commit transaction
    			conn.commit();
    			result = Suggest.SUCCESS;
    			System.out.println("Batch update thành công!");
    		}

    	} catch (SQLException e) {
    		System.err.println("Lỗi khi thực hiện batch update. Đang thực hiện rollback...");
    		e.printStackTrace();
    		// FileLogger.log(e.getStackTrace(), LogType.ERROR);

    		// 3. Nếu có bất kỳ lỗi nào, rollback toàn bộ transaction
    		try {
    			if (conn != null) {
    				conn.rollback();
    				System.out.println("Rollback thành công.");
    			}
    		} catch (SQLException ex) {
    			System.err.println("Lỗi khi rollback transaction.");
    			ex.printStackTrace();
    			// FileLogger.log(ex.getStackTrace(), LogType.ERROR);
    		}

    		result = Suggest.FAIL;
    	} finally {
    		// Luôn đóng kết nối sau khi hoàn thành
    		try {
    			if (conn != null) {
    				conn.close();
    			}
    		} catch (SQLException e) {
    			e.printStackTrace();
    		}
    	}
    	return result;
    }
    
    public static String upsertAll_CreateOrder(ExecPaymentAuto exec) {
        Connection conn = null;
        PreparedStatement psCheckBatch = null;
        PreparedStatement psInsertBatch = null;
        PreparedStatement psInsertOrder = null;
        PreparedStatement psUpdateJobs  = null;

        String step = "BEGIN"; // để log biết lỗi ở bước nào

        try {
            conn = getConnection();
            if (conn == null) return Suggest.SYSTEM_BUSY;
            conn.setAutoCommit(false);

            OrderBatch ob = exec.getOrderBatch();
            OrderPayment op = exec.getOrderPayment();

            // CHECK_BATCH
            step = "CHECK_BATCH";
            boolean batchExists = false;
            String sqlCheck = "SELECT 1 FROM TBL_ORDER_BATCHES WHERE BATCH_ID = ? LIMIT 1";
            psCheckBatch = conn.prepareStatement(sqlCheck);
            psCheckBatch.setString(1, ob.getBatchId());
            try (ResultSet rs = psCheckBatch.executeQuery()) {
                batchExists = rs.next();
            }

            // INSERT_BATCH (nếu chưa tồn tại)
            if (!batchExists) {
                step = "INSERT_BATCH";
                String sqlBatch = "INSERT INTO TBL_ORDER_BATCHES (" +
                        " BATCH_ID, BATCH_TYPE, STATUS, BILL_STATUS, START_BILL_TIME, BILL_COUNT," +
                        " RECON_STATUS, START_RECON_TIME, RECON_COUNT," +
                        " ACCOUNT_ID, LEADER, MANAGER, CYCLE_TYPE, START_TIME, CONFIRM_TIME, END_TIME, PARTNER_ID, MAPPING_ID" +
                        ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                psInsertBatch = conn.prepareStatement(sqlBatch);
                int i = 1;
                psInsertBatch.setString(i++, ob.getBatchId());
                psInsertBatch.setString(i++, ob.getBatchType());
                psInsertBatch.setString(i++, ob.getStatus());
                psInsertBatch.setString(i++, ob.getBillStatus());
                psInsertBatch.setTime  (i++, exec.getBillTime());
                psInsertBatch.setObject(i++, ob.getBillCount());
                psInsertBatch.setString(i++, ob.getReconStatus());
                psInsertBatch.setTime  (i++, exec.getReconTime());
                psInsertBatch.setObject(i++, ob.getReconCount());
                psInsertBatch.setString(i++, ob.getAcountId()); // kiểm tra đúng getter
                psInsertBatch.setString(i++, ob.getLeader());
                psInsertBatch.setString(i++, ob.getManager());
                psInsertBatch.setString(i++, exec.getCycleType());
                psInsertBatch.setTime  (i++, DateTimeTool.toSqlTimeOrEod(exec.getStartTime()));
                psInsertBatch.setTime  (i++, DateTimeTool.toSqlTimeOrEod(exec.getConfirmTime()));
                psInsertBatch.setTime  (i++, DateTimeTool.toSqlTimeOrEod(exec.getEndTime()));
                psInsertBatch.setString(i++, ob.getPartnerId());
                psInsertBatch.setInt(i++, ob.getMappingId());

                int affBatch = psInsertBatch.executeUpdate();
                if (affBatch <= 0) {
                   Helper.logFailStep(step, "affectedRows=" + affBatch,
                            "batchId=" + ob.getBatchId());
                    conn.rollback();
                    return Suggest.FAIL;
                }
            }

            // INSERT_ORDER
            step = "INSERT_ORDER";
            String sqlOrder = "INSERT INTO TBL_ORDER_PAYMENTS " +
                    "(ORDER_ID, PARTNER_ID, ACCOUNT_ID, STATUS, REASON, LEADER, MANAGER, BATCH_ID) " +
                    "VALUES (?,?,?,?,?,?,?,?)";
            psInsertOrder = conn.prepareStatement(sqlOrder);
            int j = 1;
            psInsertOrder.setString(j++, op.getOrderId());
            psInsertOrder.setString(j++, op.getPartnerId());
            psInsertOrder.setString(j++, op.getAccountId());
            psInsertOrder.setString(j++, op.getStatus());
            psInsertOrder.setString(j++, op.getReason());
            psInsertOrder.setString(j++, op.getLeader());
            psInsertOrder.setString(j++, op.getManager());
            psInsertOrder.setString(j++, op.getBatchId());

            int affOrder = psInsertOrder.executeUpdate();
            if (affOrder <= 0) {
            	Helper.logFailStep(step, "affectedRows=" + affOrder,
                        "orderId=" + op.getOrderId(), "batchId=" + op.getBatchId());
                conn.rollback();
                return Suggest.FAIL;
            }

            // UPDATE_JOBS (batch update)
            List<ContractBillingJob> jobs = exec.getContractBillingJobs();
            if (jobs != null && !jobs.isEmpty()) {
                step = "UPDATE_JOBS";
                String sqlJobs = "UPDATE TBL_CONTRACT_BILLING_JOBS " +
                        "SET ORDER_ID = ?, IS_GROUPED = 1, UPDATED_TIME = NOW() " +
                        "WHERE BILL_ID = ?";
                psUpdateJobs = conn.prepareStatement(sqlJobs);

                for (ContractBillingJob job : jobs) {
                    psUpdateJobs.setString(1, op.getOrderId());
                    psUpdateJobs.setString(2, job.getBillId());
                    psUpdateJobs.addBatch();
                }
                int[] counts = psUpdateJobs.executeBatch();

                // Kiểm tra kết quả từng câu lệnh trong batch
                for (int k = 0; k < counts.length; k++) {
                    int c = counts[k];
                    // SUCCESS_NO_INFO = -2 -> chấp nhận; EXECUTE_FAILED = -3 -> fail; 0 -> không update hàng nào -> fail
                    if (c == java.sql.Statement.EXECUTE_FAILED || c == 0) {
                        String billId = jobs.get(k).getBillId();
                        Helper.logFailStep(step, "updateCount=" + c, "billId=" + billId, "orderId=" + op.getOrderId());
                        conn.rollback();
                        return Suggest.FAIL;
                    }
                }
            }

            // OK -> commit
            conn.commit();
            return Suggest.SUCCESS;

        } catch (SQLException e) {
            // Log chi tiết theo step hiện tại
        	Helper.logSqlException(step, e, exec);
            safeRollback(conn);

            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("Duplicate entry")) {
                // giữ nguyên hành vi duplicate cho ORDER_ID
                return Suggest.ORDER_ID_OR_TRANSACTION_ID_DUPLICATED;
            }
            return Suggest.FAIL;

        } catch (Exception e) {
        	Helper.logGenericException(step, e, exec);
            safeRollback(conn);
            return Suggest.FAIL;

        } finally {
            closeQuietly(psUpdateJobs);
            closeQuietly(psInsertOrder);
            closeQuietly(psInsertBatch);
            closeQuietly(psCheckBatch);
            releaseConnection(conn, null, null);
        }
    }

    private static void safeRollback(Connection c) { try { if (c != null) c.rollback(); } catch (Exception ignore) {} }
    private static void closeQuietly(AutoCloseable c) { try { if (c != null) c.close(); } catch (Exception ignore) {} }
    
 // lấy CONTRACT_ID (TARGET) theo orderId từ giao dịch REJ/T005
    private static List<String> findContractIdsT005ByOrder(Connection conn, String orderId) throws SQLException {
        String sql = "SELECT DISTINCT TARGET " +
                     "FROM TBL_TRANSACTIONS " +
                     "WHERE ORDER_ID = ? AND STATUS = 'REJ' AND REASON LIKE 'T005 - Hủy truy vấn%'";
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String target = rs.getString(1);
                    if (target != null && !target.isEmpty()) ids.add(target);
                }
            }
        }
        return ids;
    }

    /**
     * Reset ORDER_ID & IS_GROUPED cho các bill thuộc CONTRACT_ID (target) bị REJ/T005 của orderId.
     * Logic: SELECT TARGET -> UPDATE từng CONTRACT_ID theo (CONTRACT_ID, ORDER_ID).
     */
    public static String resetJobsRejT005ByOrder(String orderId) {
        String step = "RESET_JOBS_REJ_T005";
        Connection conn = null;
        PreparedStatement psUpd = null;
        try {
            conn = getConnection();
            if (conn == null) return Suggest.SYSTEM_BUSY;
            conn.setAutoCommit(false);

            // lấy danh sách CONTRACT_ID cần reset
            List<String> contractIds = findContractIdsT005ByOrder(conn, orderId);

            // Không có gì để reset -> coi như SUCCESS
            if (contractIds.isEmpty()) {
                String info = String.format("[%s] orderId=%s | nothing-to-reset", step, orderId);
                System.out.println(info);
                try { FileLogger.log(info, LogType.AUTOPAYMENT); } catch (Exception ignore) {}
                conn.commit();
                return Suggest.SUCCESS;
            }

            // update lần lượt (batch)
            String sqlUpd = "UPDATE TBL_CONTRACT_BILLING_JOBS " +
                            "SET ORDER_ID = '', IS_GROUPED = 0, UPDATED_TIME = NOW(), PREV_ORDER_ID = ORDER_ID " +
                            "WHERE CONTRACT_ID = ? AND ORDER_ID = ?";
            psUpd = conn.prepareStatement(sqlUpd);
            for (String contractId : contractIds) {
                psUpd.setString(1, contractId);
                psUpd.setString(2, orderId);
                psUpd.addBatch();
            }
            int[] counts = psUpd.executeBatch();

            // kiểm tra kết quả batch
            int ok = 0, fail = 0;
            for (int c : counts) {
                if (c == java.sql.Statement.EXECUTE_FAILED) fail++;
                else ok++; // c==0 cũng coi là ok: có thể job không còn match điều kiện
            }

            conn.commit();

            String log = String.format("[%s] orderId=%s | contracts=%d | updated=%d | failed=%d | first=%s",
                    step, orderId, contractIds.size(), ok, fail,
                    contractIds.get(0));
            System.out.println(log);
            try { FileLogger.log(log, LogType.AUTOPAYMENT); } catch (Exception ignore) {}

            return (fail == 0) ? Suggest.SUCCESS : Suggest.SUCCESS; // vẫn SUCCESS, vì 0 row update là hợp lệ

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ignore) {}
            String err = String.format("[DB-ERROR] step=%s | orderId=%s | sqlState=%s | code=%d | msg=%s",
                    step, orderId, e.getSQLState(), e.getErrorCode(), e.getMessage());
            System.err.println(err);
            try { FileLogger.log(err, LogType.ERROR); FileLogger.log(e.getStackTrace(), LogType.ERROR); } catch (Exception ignore) {}
            return Suggest.FAIL;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ignore) {}
            String err = String.format("[APP-ERROR] step=%s | orderId=%s | msg=%s", step, orderId, e.getMessage());
            System.err.println(err);
            try { FileLogger.log(err, LogType.ERROR); FileLogger.log(e.getStackTrace(), LogType.ERROR); } catch (Exception ignore) {}
            return Suggest.FAIL;
        } finally {
            try { if (psUpd != null) psUpd.close(); } catch (Exception ignore) {}
            releaseConnection(conn, null, null);
        }
    }


}

/**
 * 
 */
package vn.paytech.connect;

import java.text.SimpleDateFormat;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import com.sun.jersey.core.util.MultivaluedMapImpl;

import vn.paytech.commons.Function;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.PartnerDAO;
import vn.paytech.entities.Execution;
import vn.paytech.entities.Partner;
import vn.paytech.entities.Resource;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.securities.RSA;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;
import vn.paytech.utilities.MD5;

/**
 * @author Admin
 *
 */
public class ProxyGW {
	
	public static String notifyBalance(Execution exec) {
		String result	 = Suggest.SYSTEM_BUSY;
		String requestId = Commons.getUUID();
		//
		//
		Partner partner = PartnerDAO.getPartner(exec.getExecutionPayment().getPartnerId());
		String secret = partner.getSecret();
		String partnerId = partner.getPartnerId();
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
		WebResource webResource = client.resource(partner.getUrlIpn());
		//	-----------------------------------		
		ClientResponse response = null;
		try {
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			Resource res = exec.getResource();
			
			String receiveTime= getTimeNow(); 
			Long amountPayment = exec.getExecutionPayment().getPaymentAmount();
			String checkSum = MD5.hash(partnerId + res.getAccountId() + requestId + Function.CALL_BACK_VA + exec.getExecutionPayment().getRequestId() + res.getResourceId() + res.getAccountNumber() + amountPayment + exec.getStatusDeposit() + receiveTime + secret);
			
			String signatureStr =  partner.getPartnerId() + res.getAccountId() + requestId + receiveTime;
			String signature = "";
			try {
				signature = RSA.sign(signatureStr, partner.getPrivateKeyIpn()).replaceAll("[\\n\\r]+", "");
			} catch (Exception e) {
			}
			
			//String checkSum = MD5.hash(partnerId + res.getAccountId() + requestId + Function.CALL_BACK_VA + exec.getExecutionPayment().getRequestId() + res.getResourceId() + res.getAccountNumber() + amountPayment + receiveTime + secret);
			FileLogger.log(">> checkSum: [requestId: "+requestId+" | checkSum: "+checkSum+" | checkSumBefore: "+partnerId + res.getAccountId() + requestId + Function.CALL_BACK_VA + exec.getExecutionPayment().getRequestId() + res.getResourceId() + res.getAccountNumber() + amountPayment+ exec.getStatusDeposit() + receiveTime + secret+"]", LogType.EXECUTE);
			FileLogger.log(
					">> Retry Request NotifyBalance: [PartnerId: " + partner.getPartnerId() +" | urlIPN: " + partner.getUrlIpn() +"| mappingId: " + exec.getResource().getResourceId() + " | requestId: "
							+ requestId + "  | amount: " + amountPayment + " | body: " + res.toJSON()
							+ " | checkSum: " + checkSum + " | statusDeposit: " + exec.getStatusDeposit() +" | signature: " + signature + "]",
							LogType.EXECUTE);
			
			values.add("function", 			Function.CALL_BACK_VA);
			values.add("transactionId",    	exec.getExecutionPayment().getRequestId());
			values.add("resourceId",    	exec.getResource().getResourceId());
			
			values.add("mappingId", 		res.getMappingId());
			values.add("accountNumber", 	res.getAccountNumber());
			values.add("accountName", 		res.getAccountName());	
			values.add("issuerId",			res.getIssuerId());
			values.add("issuerName",		res.getIssuerName());
			values.add("status",			exec.getStatusDeposit());
			
			values.add("type",				res.getType());
			values.add("amount",			amountPayment);
			
			values.add("receiveTime",		receiveTime);			
			values.add("checksum",			checkSum);
			
			response = webResource	.header("requestId", 		requestId)
									.header("accountId", 		exec.getExecutionPayment().getAccountId())
									.header("partnerId", 		exec.getExecutionPayment().getPartnerId())
									.header("requestTime", 		receiveTime)
									.header("channel", 			"teller_v2")
									.header("signature", 		signature)
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getLocalizedMessage(), LogType.ERROR);
		}
		if(response == null)
			return Suggest.PENDING;
		else if (response.getStatus() != 200)
			return Suggest.PENDING;
		
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> CREATE: [requestId: "+requestId+" | "+jsonResponse+"]", LogType.EXECUTE);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			//String	message		= x.get("message").toString();
			//String	reason		= x.get("data").toString();
			
			System.out.println(">> code: " + code);
			//System.out.println(">> Message: " + message);
			//System.out.println(">> Reason: " + reason);
			
			switch (code) {
//			// Mã lỗi vitapay
//			case "501": // Đơn hàng đã hoàn thành
//			case "2005":
//			case "000": // Thành công
//			case "3002":
//			case "253":
//			case "254":
//				result = Suggest.SUCCESS;
//				break;
//
//			case "009": // Lỗi hệ thống
//				result = Suggest.SYSTEM_BUSY;
//				break;
//
//			case "3001": // Không tìm thấy thông tin giao dịch
//			case "504":
//			case "2004":
//			case "505":
//			case "211":
//			case "606":
//			case "2012":// Sai số tiền
//				result = Suggest.FAIL;
//				// cảnh báo
//				NotificationProcessor _notify = new NotificationProcessor(">> notifyBalance: [ notifyBalance: FAIL | mappingId: " + exec.getResource().getResourceId() + " | jsonResponse:" + jsonResponse + "]");
//				_notify.start();
//				break;

			// Mã lỗi các đối tác khác
			case "DUP": // Đơn hàng đã hoàn thành
			case "SUC": // Thành công
				result = Suggest.SUCCESS;
				break;

			//
			case "NOF": // Không tìm thấy thông tin giao dịch
			case "WOA": // Thông tin không khớp/sai tien
			case "FAI": // Các trường hợp khác: sai chữ ký
			case "WOR": // Sai trạng thái & điều kiện giao dịch
				result = Suggest.FAIL;

				// cảnh báo
				NotificationProcessor notify = new NotificationProcessor(">> notifyBalance: [ notifyBalance: FAIL | mappingId: " + exec.getResource().getResourceId() + " | jsonResponse:" + jsonResponse + "]");
				notify.start();
				break;

			//
			case "BUS":// Lỗi hệ thống
				result = Suggest.SYSTEM_BUSY;
				break;
			default:
				result = Suggest.PENDING;
				break;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getLocalizedMessage(), LogType.ERROR);
		}
		return result;	
	}

	public static String getTimeNow(){
		SimpleDateFormat format = new SimpleDateFormat(MainConfig.FORMATTER_DATETIME);
		return format.format(new Date());
}
	
}

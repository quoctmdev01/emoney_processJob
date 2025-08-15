package vn.paytech.connect;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import com.sun.jersey.core.util.MultivaluedMapImpl;

import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.AccountDAO;
import vn.paytech.dao.ContractBillingJobDAO;
import vn.paytech.dao.ContractDAO;
import vn.paytech.dao.OrderBatchDAO;
import vn.paytech.dao.OrderDAO;
import vn.paytech.dao.OrderPaymentDAO;
import vn.paytech.entities.Account;
import vn.paytech.entities.CancelLog;
import vn.paytech.entities.ContractBillingJob;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Order;
import vn.paytech.entities.OrderPayment;
import vn.paytech.entities.Telegram;
import vn.paytech.entities.Transaction;
import vn.paytech.notification.NotificationProcessor;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;
import vn.paytech.utilities.MD5;

public class MainAPI {
	
	protected static Hashtable<String, Long> CHANNELS = new Hashtable<String, Long>();
	
	public static String getTimeNow(){
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
		return format.format(new Date());
	}
	
	public static Hashtable<String, Long> getCHANNELS() {
		return CHANNELS;
	}
	public static void setCHANNELS(Hashtable<String, Long> cHANNELS) {
		CHANNELS = cHANNELS;
	}

	public static String queryTransaction(Transaction trans) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"QUERY_TRANSACTIONS");
			values.add("accountId", 	trans.getAccountId());
			values.add("partnerId", 	trans.getPartnerId());
			values.add("orderId", 		trans.getOrderId());
			values.add("transactionId", trans.getTransactionId());
			values.add("status", 		trans.getStatus());
			values.add("reason", 		"PendingJOB");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(trans.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		trans.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			trans.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			trans.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [referenceId: "+trans.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			
			//	Mapping for 409 
			if(code.equalsIgnoreCase("SUC")) {
				
				JSONObject xTrans 			= 	(JSONObject) new JSONParser().parse(x.get("transaction").toString());
				String 	providerCode 		=	xTrans.get("providerCode").toString();
				String	providerMessage		= 	xTrans.get("providerMessage").toString();
				String 	target				=	xTrans.get("target").toString();
				//
				System.out.println(">> ProviderCode: " + providerCode);
				System.out.println(">> ProviderMessage: " + providerMessage);
				//
				if(MainConfig.CHANNEL_LOCKED_CODES.contains("["+providerCode+"]")) {
					CHANNELS.put(target.substring(0, 4), (new Date()).getTime());
				}
				//	else expired time	
			}
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	public static String inquiryTransaction(Transaction trans) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"INQUIRY_TRANSACTIONS");
			values.add("accountId", 	trans.getAccountId());
			values.add("partnerId", 	trans.getPartnerId());
			values.add("orderId", 		trans.getOrderId());
			values.add("transactionId", trans.getTransactionId());
			// values.add("status", 		trans.getStatus());
			// values.add("reason", 		"PendingJOB");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(trans.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		trans.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			trans.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			trans.setReason("HTTP Status: " + response.getStatus());
			System.out.println(response.toString());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [referenceId: "+trans.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	public static String retryTransaction(Transaction trans) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"RETRY_TRANSACTIONS");
			values.add("accountId", 	trans.getAccountId());
			values.add("partnerId", 	trans.getPartnerId());
			values.add("orderId", 		trans.getOrderId());
			values.add("transactionId", trans.getTransactionId());
			// values.add("status", 		trans.getStatus());
			// values.add("reason", 		"PendingJOB");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(trans.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		trans.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			trans.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			trans.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [referenceId: "+trans.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			//	Mapping for 409 
			if(code.equalsIgnoreCase("SUC")) {
				
				JSONObject xTrans 			= 	(JSONObject) new JSONParser().parse(x.get("transaction").toString());
				String 	providerCode 		=	xTrans.get("providerCode").toString();
				String	providerMessage		= 	xTrans.get("providerMessage").toString();
				String 	target				=	xTrans.get("target").toString();
				//
				System.out.println(">> ProviderCode: " + providerCode);
				System.out.println(">> ProviderMessage: " + providerMessage);
				//
				if(MainConfig.CHANNEL_LOCKED_CODES.contains("["+providerCode+"]")) {
					CHANNELS.put(target.substring(0, 4), (new Date()).getTime());
				}
				//	else expired time	
			}
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	public static String reverseTransaction(Transaction trans) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"CONFIRM_REVERSES");
			values.add("accountId", 	trans.getAccountId());
			values.add("partnerId", 	trans.getPartnerId());
			values.add("orderId", 		trans.getOrderId());
			values.add("transactionId", trans.getTransactionId());
			values.add("status", 		"REC");
			values.add("reason", 		"HoÃ n tráº£ tá»± Ä‘á»™ng");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(trans.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		trans.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			trans.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			trans.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [referenceId: "+trans.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
//			//	Mapping for 409 
//			if(code.equalsIgnoreCase("SUC")) {
//				
//				JSONObject xTrans 			= 	(JSONObject) new JSONParser().parse(x.get("transaction").toString());
//				String 	providerCode 		=	xTrans.get("providerCode").toString();
//				String	providerMessage		= 	xTrans.get("providerMessage").toString();
//				String 	target				=	xTrans.get("target").toString();
//				//
//				System.out.println(">> ProviderCode: " + providerCode);
//				System.out.println(">> ProviderMessage: " + providerMessage);
//				//
//				if(MainConfig.CHANNEL_LOCKED_CODES.contains("["+providerCode+"]")) {
//					CHANNELS.put(target.substring(0, 4), (new Date()).getTime());
//				}
//				//	else expired time	
//			}
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	public static String queryCancel(Transaction trans) {
		
		String result	 = Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"CONFIRM_CANCEL_TRANSACTIONS");
			values.add("accountId", 	trans.getAccountId());
			values.add("partnerId", 	trans.getPartnerId());
			values.add("requestId", 	trans.getRequestId());
			values.add("transactionId", trans.getTransactionId());
			values.add("status", 		"REVOID");
			values.add("reason", 		"Inquiry Cancel Pending");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(trans.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		trans.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			trans.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			trans.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> Query Cancel: [referenceId: "+trans.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	// Tao don hang - Thuongnv
	public static String registerOrder(ExecPaymentAuto execPaymentAutos) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {
			
//			->	accountId
//			->	partnerId
//			--
//			->	refer
//			->	secret
//			->	autoCharge
//			->	email
//			--
//			->	products 
//				->	productId 
//				->	target
//				->	amount 
//				->	quantity
			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"REGISTER_ORDERS");
			values.add("accountId", 	execPaymentAutos.getAccountId());
			values.add("partnerId", 	execPaymentAutos.getPartnerId());
			values.add("orderId", 		execPaymentAutos.getOrderId());
			values.add("refer", 		execPaymentAutos.getRefer());
			values.add("secret", 		execPaymentAutos.getSecret());
			values.add("autoCharge", 	execPaymentAutos.getAutoCharge());
			values.add("email", 		execPaymentAutos.getEmail());
			values.add("products", 		execPaymentAutos.getProducts());
			values.add("reason", 		"Register Order Auto");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(execPaymentAutos.getRequestId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		execPaymentAutos.getRequestId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
			
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			execPaymentAutos.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			execPaymentAutos.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		
		FileLogger.log(">> RECEIVE: [requestId: "+execPaymentAutos.getRequestId()+" | "+jsonResponse+"]", LogType.MAIN);		
		
		try {
			JSONObject x 		= 	(JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= 	x.get("code").toString();
			String	message		= 	x.get("reason").toString();
			//
			System.out.println(">> jsonResponse: " + x.toJSONString());
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			// Cap nhat trang thai don hang orderPayment		
			OrderPayment orderPayment = new OrderPayment();
			//orderPayment.setMappingId(execPaymentAutos.getMappingId());
			orderPayment.setOrderId(execPaymentAutos.getOrderId());					
			orderPayment.setOldStatus("REQ");
			
			// save orderPayment
			if(code.equalsIgnoreCase("SUC")) {
				
				result = Suggest.SUCCESS;
				
				JSONObject xOrder 		= 	(JSONObject) new JSONParser().parse(x.get("order").toString());
				String 	orderId 		=	xOrder.get("orderId").toString();
				String 	partnerId 		=	xOrder.get("partnerId").toString();
				String 	accountId 		=	xOrder.get("accountId").toString();
				String 	status 			=	xOrder.get("status").toString();
				String 	reason			=	xOrder.get("message").toString();
				
				if(status.equalsIgnoreCase("REA")) {
					
					// Cap nhat trang thai don hang orderPayment		
					orderPayment.setStatus("REA");
					orderPayment.setOrderStatus("REA");
					orderPayment.setReason(reason);
					
					String updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
					if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						System.out.println(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						
						NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						notify.start();
						return Suggest.SYSTEM_BUSY;
					}
					
//					System.out.println(">> Cap nhat yc gui mail thong bao cuoc ngay");
					// Gui mail thong bao cuoc					
					// Update send to 099 // Cho gui mail
//					execPaymentAutos.setOrderId(orderId);
//					execPaymentAutos.setStatus(status);
//					execPaymentAutos.setBillCount(0);
//					execPaymentAutos.setBillStatus("099");
//					
//					String sendMail = OrderBatchDAO.updateStatusSendMail(execPaymentAutos);
//					if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
//						System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
//						
//						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
//						notify.start();
//					}
					
					//	Co can duyet don ngay khong ???
					
					
				}
				else if(status.equalsIgnoreCase("REJ")) {
					
					// Cap nhat trang thai don hang orderPayment
					orderPayment.setStatus("REJ");
					orderPayment.setOrderStatus("REJ");
					orderPayment.setReason(reason);
					
					String updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
					if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						System.out.println(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						
						NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
						notify.start();
						return Suggest.SYSTEM_BUSY;
					}
					
				}
				
			}
			else if(code.equalsIgnoreCase("INV")) {
				
				orderPayment.setStatus("REJ");
				orderPayment.setOrderStatus("REJ");
				orderPayment.setReason(message);
				
				String updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
				if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					System.out.println(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
					
					NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
					notify.start();
					return Suggest.SYSTEM_BUSY;
				}
				
				
				return Suggest.FAIL;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	// Duyet don hang - Thuongnv
	public static String confirmOrder(ExecPaymentAuto execPaymentAutos) {
		
//		UPDATE				
		OrderPayment orderPayment = new OrderPayment();
		orderPayment.setOrderId(execPaymentAutos.getOrderId());
		orderPayment.setPartnerId(execPaymentAutos.getPartnerId());
		orderPayment.setAccountId(execPaymentAutos.getAccountId());
		orderPayment.setOldStatus("REA");
		orderPayment.setStatus("APP");
		orderPayment.setOrderStatus("APP");
		orderPayment.setReason("Đã duyệt");
		
		String updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
		if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
			
			System.out.println(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
			
			NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
			notify.start();
			return Suggest.SYSTEM_BUSY;
		}
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {
			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"CONFIRM_ORDERS");
			values.add("accountId", 	execPaymentAutos.getAccountId());
			values.add("partnerId", 	execPaymentAutos.getPartnerId());
			values.add("orderId", 		execPaymentAutos.getOrderId());
			values.add("status", 		execPaymentAutos.getStatus());
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(execPaymentAutos.getRequestId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		execPaymentAutos.getRequestId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			execPaymentAutos.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			execPaymentAutos.setReason("HTTP Status: " + response.getStatus());
			System.out.println(response.toString());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [requestId: "+execPaymentAutos.getRequestId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Confirm Code: " + code);
			System.out.println(">> Confirm Message: " + message);
			
			if(code.equalsIgnoreCase("SUC")) {
				//	DO NOTHING
				result = Suggest.SUCCESS;
				
				JSONObject xOrder	= 	(JSONObject) new JSONParser().parse(x.get("order").toString());
				String 	orderId		=	xOrder.get("orderId").toString();
				String 	status		=	xOrder.get("status").toString();
				String 	partnerId	=	xOrder.get("partnerId").toString();
				String 	accountId	=	xOrder.get("accountId").toString();
				
				
				
				if(status.equalsIgnoreCase("SUC")) {
					
					//	Cap nhat trang thai don hang orderPayment
					orderPayment.setOldStatus("REA");
					orderPayment.setStatus("SUC");
					orderPayment.setOrderStatus("SUC");
					orderPayment.setReason("Gạch nợ Thành công");					
					
				} else if(status.equalsIgnoreCase("FAI") && message.contains("BL010")) {
					
					// ThuongNV
					orderPayment.setOldStatus("REA");
					orderPayment.setStatus("FAI");
					orderPayment.setOrderStatus("FAI");
					orderPayment.setReason("Gạch nợ Thất bại");
					
					//	QuocTM Cảnh báo tele số dư không đủ
					try {
						Order order = OrderDAO.getOrder(orderPayment.getOrderId());
						if (Suggest.ORDER_ID_WRONG.equals(order.getStatus())) {
							FileLogger.log(">> RESULT SEND TELEGRAM NOT FOUND ORDER: "+orderPayment.getOrderId()+"]", LogType.MAIN);
						}
						
						Account account = AccountDAO.getAccount(order.getAccountId());
						if (account == null) {
							FileLogger.log(">> RESULT SEND TELEGRAM NOT BALANCE ORDER: "+orderPayment.getOrderId()+"]", LogType.MAIN);
						}
						
						long balance = account.getBalance();
						long depositBalance = order.getTotalAmount() - balance;
						
						StringBuilder sb = new StringBuilder();
						sb.append("🆘💰*CẢNH BÁO SỐ DƯ KHÔNG ĐỦ* 💰🆘\n");
						sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Đại lý", 15), Commons.getAlignedString(order.getAccountId(), 18)));
						sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Tiền cần thanh toán",15), Commons.getAlignedString(String.valueOf(order.getTotalAmount()),18)));
						sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Số dư hiện tại",15), Commons.getAlignedString(String.valueOf(balance),18)));
						sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Tiền cần nạp thêm",15), Commons.getAlignedString(String.valueOf(depositBalance),18)));
						sb.append(String.format("`%s: %s`\n", Commons.getAlignedString("Mã đơn hàng",15), Commons.getAlignedString(order.getOrderId(),18)));
						
						//sb.append(pendingSb);
						String resultSendTelegram = ProviderHub.sendTelegramProviderHub(new Telegram(MainConfig.REPORT_BOT_ID, MainConfig.REPORT_GROUP_ID, sb.toString()));
						FileLogger.log(">> RESULT SEND TELEGRAM " + resultSendTelegram + "]", LogType.MAIN);
					} catch (Exception e) {
					}					
					
				}
					
				// updateOrderPayment
				updateOrderPayment = ContractDAO.updateOrderPayment(orderPayment);
				if(updateOrderPayment.equalsIgnoreCase(Suggest.SUCCESS) == false) {
					
					System.out.println(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
					
					NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateOrderPayment+" | "+orderPayment.toJSON()+"]");
					notify.start();
					return Suggest.SYSTEM_BUSY;
				}
				
				// Gui mail thong bao doi soat
				if(orderPayment.getStatus().equalsIgnoreCase("SUC")) {
					// Update send to 099 // Cho gui mail
					execPaymentAutos.setStatus(status);
					execPaymentAutos.setReconStatus("099");
					execPaymentAutos.setReconCount(0);
					
					String sendMail 	= 	OrderBatchDAO.updateStatusSendMail(execPaymentAutos);
					
					if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						
						NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
						notify.start();
					}
				}
				
			}			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		
		return result;	
	}
	
	public static String inquiryCancel(CancelLog cancelLog) {
		
		String result	= Suggest.SYSTEM_BUSY;
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
		//	-----------------------------------		
		ClientResponse response = null;
		try {			
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			values.add("function", 		"INQUIRY_CANCEL_TRANSACTIONS");
			values.add("requestId", 	cancelLog.getRequestId());
			values.add("accountId", 	cancelLog.getAccountId());
			values.add("partnerId", 	cancelLog.getPartnerId());
			
			values.add("orderId", 		cancelLog.getOrderId());
			values.add("transactionId", cancelLog.getTransactionId());
			
			values.add("status", 		cancelLog.getStatus());
			values.add("reason", 		"Inquiry Cancel Pending");
			
			response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
									.header("checksum", 	MD5.hash(cancelLog.getReferenceId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
									.header("traceId", 		cancelLog.getReferenceId())
									.header("requestTime", 	getTimeNow())
									.type("application/x-www-form-urlencoded")
									.post(ClientResponse.class, values);
		} catch (Exception e) {
			
			response = null;
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		if(response == null){
			
			cancelLog.setReason("RESPONSE NULL");
			return Suggest.PENDING;
		}
		else if (response.getStatus() != 200) {
			
			cancelLog.setReason("HTTP Status: " + response.getStatus());
			return Suggest.PENDING;
		}
		String	jsonResponse	=	response.getEntity(String.class);
		System.out.println(">> JSON: " + jsonResponse);
		FileLogger.log(">> RECEIVE: [referenceId: "+cancelLog.getReferenceId()+" | "+jsonResponse+"]", LogType.MAIN);
		//
		try {
			JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
			String 	code 		= x.get("code").toString();
			String	message		= x.get("message").toString();
			//
			System.out.println(">> Code: " + code);
			System.out.println(">> Message: " + message);
			
			//	DO NOTHING
			result = Suggest.SUCCESS;
			
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}
		return result;	
	}
	
	public static String queryCustomer(ExecPaymentAuto execPaymentAutos) {
			
			String result	= Suggest.SYSTEM_BUSY;
			//
			Client client = Client.create();
			client.setConnectTimeout(MainConfig.ECOLLECT_MAIN_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.ECOLLECT_MAIN_URL);
			//	-----------------------------------		
			ClientResponse response = null;
			try {
				
//				->	accountId
//				->	partnerId
//				--
//				->	refer
//				->	secret
//				->	autoCharge
//				->	email
//				--
//				->	products 
//					->	productId 
//					->	target
//					->	amount 
//					->	quantity
				
				MultivaluedMapImpl values = new MultivaluedMapImpl();
				values.add("function", 		"REGISTER_ONES");
				values.add("accountId", 	execPaymentAutos.getAccountId());
				values.add("partnerId", 	execPaymentAutos.getPartnerId());
				values.add("refer", 		execPaymentAutos.getRefer());
				values.add("secret", 		execPaymentAutos.getSecret());
				values.add("autoCharge", 	execPaymentAutos.getAutoCharge());
				values.add("products", 		execPaymentAutos.getProducts());
				values.add("reason", 		"Query Customer Auto");
				
				response = webResource	.header("clientId", 	MainConfig.CLIENT_ID)
										.header("checksum", 	MD5.hash(execPaymentAutos.getRequestId() + MainConfig.CLIENT_ID + MainConfig.CLIENT_KEY))
										.header("traceId", 		execPaymentAutos.getRequestId())
										.header("requestTime", 	getTimeNow())
										.type("application/x-www-form-urlencoded")
										.post(ClientResponse.class, values);
				
			} catch (Exception e) {
				
				response = null;
				e.printStackTrace();
				FileLogger.log(e.getStackTrace(), LogType.MAIN);
			}
			if(response == null){
				
				execPaymentAutos.setReason("RESPONSE NULL");
				return Suggest.PENDING;
			}
			else if (response.getStatus() != 200) {
				
				execPaymentAutos.setReason("HTTP Status: " + response.getStatus());
				return Suggest.PENDING;
			}
			String	jsonResponse	=	response.getEntity(String.class);
			
			FileLogger.log(">> RECEIVE: [requestId: "+execPaymentAutos.getRequestId()+" | "+jsonResponse+"]", LogType.MAIN);		
			
			try {
				JSONObject x 		= 	(JSONObject) new JSONParser().parse(jsonResponse);
				String 	code 		= 	x.get("code").toString();
				String	message		= 	x.get("reason").toString();
				//
				System.out.println(">> jsonResponse: " + x.toJSONString());
				System.out.println(">> Code: " + code);
				System.out.println(">> Message: " + message);
				
				// Cap nhat trang thai don hang orderPayment		
				ContractBillingJob contractBillingJob = execPaymentAutos.getContractBillingJob();
				contractBillingJob.setOldStatus("REQ");
				
				// save orderPayment
				if(code.equalsIgnoreCase("SUC")) {
					
					result = Suggest.SUCCESS;
					
					// Lấy mảng 'transactions'
					JSONArray transactionsArray = (JSONArray) x.get("transactions");

					// Lấy đối tượng JSON đầu tiên từ mảng
					JSONObject firstTransaction = (JSONObject) transactionsArray.get(0);

					// Trích xuất dữ liệu từ đối tượng JSON đó
					String  orderId     = firstTransaction.get("orderId").toString();
					String  status      = firstTransaction.get("status").toString();
					String  reason      = firstTransaction.get("reason").toString();

					// Lưu ý: totalAmount không có trong 'transactions', nó nằm trong 'order'
					JSONObject orderObject = (JSONObject) x.get("order");
					long totalAmount = Long.parseLong(orderObject.get("totalAmount").toString());
					
					if(status.equalsIgnoreCase("REA")) {
						
						// Cap nhat trang thai don hang orderPayment		
						contractBillingJob.setStatus("SUC");
						contractBillingJob.setReason(reason);
						contractBillingJob.setAmount(totalAmount);
						
						String updateBillingJob = ContractBillingJobDAO.updateBillingJob(contractBillingJob);
						if(updateBillingJob.equalsIgnoreCase(Suggest.SUCCESS) == false) {
							
							System.out.println(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
							
							NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
							notify.start();
							return Suggest.SYSTEM_BUSY;
						}
						
						System.out.println(">> Cap nhat yc gui mail thong bao cuoc ngay");
						// Gui mail thong bao cuoc					
						// Update send to 099 // Cho gui mail
//						execPaymentAutos.setOrderId(orderId);
//						execPaymentAutos.setStatus(status);
//						execPaymentAutos.setBillCount(0);
//						execPaymentAutos.setBillStatus("099");
//						
//						String sendMail = OrderPaymentDAO.updateStatusSendMail(execPaymentAutos);
//						if(sendMail.equalsIgnoreCase(Suggest.SUCCESS) == false) {
//							System.out.println(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
//							
//							NotificationProcessor notify	=	new NotificationProcessor(">> RELOAD: [ Update: "+sendMail+" | "+execPaymentAutos.toJSON()+"]");
//							notify.start();
//						}
						
						//	Co can duyet don ngay khong ???
						
						
						/*	thuongnv: 
							+	Đang bị thừa luồng gửi mail này
						 */
						
						
					}
					else if(status.equalsIgnoreCase("REJ")) {
						
						// Cap nhat trang thai check cuoc
						contractBillingJob.setStatus("REJ");
						contractBillingJob.setReason(reason);
						
						String updateBillingJob = ContractBillingJobDAO.updateBillingJob(contractBillingJob);
						if(updateBillingJob.equalsIgnoreCase(Suggest.SUCCESS) == false) {
							
							System.out.println(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
							
							NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
							notify.start();
							return Suggest.SYSTEM_BUSY;
						}
						
					}
					
				}
				else if(code.equalsIgnoreCase("INV")) {
					
					//	thuongnv: 
					//		+	INV cần đưa về FAI -> Các mã thất bại này cần admin kiểm tra nguyên nhân sau đó admin chuyển về REQ để job xử lý thủ công lại sau
					
					contractBillingJob.setStatus("REJ");
					contractBillingJob.setReason(message);
					
					String updateBillingJob = ContractBillingJobDAO.updateBillingJob(contractBillingJob);
					if(updateBillingJob.equalsIgnoreCase(Suggest.SUCCESS) == false) {
						
						System.out.println(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
						
						NotificationProcessor notify	=	new NotificationProcessor(">> updateOrderPayment: [ Update: "+updateBillingJob+" | "+contractBillingJob.toJSON()+"]");
						notify.start();
						return Suggest.SYSTEM_BUSY;
					}
					
					return Suggest.FAIL;
				}
				
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e.getStackTrace(), LogType.MAIN);
			}
			return result;	
		}
}

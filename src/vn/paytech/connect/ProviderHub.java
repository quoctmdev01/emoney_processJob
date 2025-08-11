package vn.paytech.connect;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.google.gson.Gson;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.entities.ExecContractReg;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.entities.Telegram;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

public class ProviderHub {
	
	public static String sendMailProviderHub(ExecPaymentAuto execPaymentAutos) {
		String result	= Suggest.SYSTEM_BUSY;
		
		String type = execPaymentAutos.getTypeSendMail();
//        if ("INVALID".equals(type)) {
//            FileLogger.log(">> Execute: " + execPaymentAutos.getOrderId() + " [Trạng thái không hợp lệ]", LogType.PRVIDER_HUB);
//            return Suggest.INVALID;
//        }
		
		try {

			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL+"/reconcile/send-mail");
			
			String body = "{\"batchId\":\"" + execPaymentAutos.getOrderId() + "\", \"type\":\""+type+"\"}";
			String traceId = execPaymentAutos.getRequestId();
			FileLogger.log(">> Execute Request: "+execPaymentAutos.getOrderId()+" [traceId: "+traceId+" | " + body + "]", LogType.PROVIDER_HUB);
			
			
			ClientResponse response = null;
			try {
				
				response = webResource.header("traceId", traceId)
							.type("application/json;charset=UTF-8")
							.post(ClientResponse.class, body);
			} catch (Exception e) {
				response = null;
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}

			if (response == null) {
				// ALERT
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" [Lỗi kết nối: response == null]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute response: "+execPaymentAutos.getOrderId()+" [traceId: "+traceId+" | " + jsonResponse + "]", LogType.PROVIDER_HUB);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.PROVIDER_HUB);
				
				if ("000".equals(cthCode)) {
					return Suggest.SUCCESS;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.PROVIDER_HUB);
		}

		return result;
	}
	
	public static String sendTelegramProviderHub(Telegram request) {
		String result	= Suggest.SYSTEM_BUSY;
		
		try {
			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL+"/report/send-telegram");
			
			//WebResource webResource = client.resource("http://localhost:9898/provider-hub/api/v1/report/send-telegram");
			
			//String body = "{\"botID\": " + request.getBotId() + ", \"chatID\": " + request.getGroupId() + ", \"text\": \"" + request.getText() + "\"}";
			
			Gson gson = new Gson();
	        String body = gson.toJson(request);
			
			System.out.println(body);
			FileLogger.log(">> Execute Request SendTelegram: "+body, LogType.PROVIDER_HUB);
			
			ClientResponse response = null;
			try {
				
				response = webResource.header("traceId", "")
							.type("application/json;charset=UTF-8")
							.post(ClientResponse.class, body);
			} catch (Exception e) {
				response = null;
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}

			if (response == null) {
				// ALERT
				FileLogger.log(">> Execute Response SendTelegram: response = null [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute Response SendTelegram:" + jsonResponse , LogType.PROVIDER_HUB);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute Response SendTelegram: status = "+response.getStatus()+" [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				
				FileLogger.log(">> Execute Response SendTelegram:  Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.PROVIDER_HUB);
				
				if ("000".equals(cthCode)) {
					return Suggest.SUCCESS;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.PROVIDER_HUB);
		}

		return result;
	}
	
	
	public static String sendRegisterProviderHub(ExecContractReg execContractReg) {
		String result	= Suggest.SYSTEM_BUSY;
		
		try {

			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL + "/electric-data/register");
			
			String body = "{\"customerId\":\"" + execContractReg.getContractReg().getContractId() +"\"}";
			String traceId = execContractReg.getRequestId();
			FileLogger.log(">> Execute Request: [traceId: "+traceId+" | " + body + "]", LogType.PROVIDER_HUB);
			
			
			ClientResponse response = null;
			try {
				
				response = webResource.header("traceId", traceId)
							.type("application/json;charset=UTF-8")
							.post(ClientResponse.class, body);
			} catch (Exception e) {
				response = null;
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}

			if (response == null) {
				// ALERT
				FileLogger.log(">> Execute: traceId:"+traceId+" [Lỗi kết nối: response == null]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute response traceId: "+traceId+" [traceId: "+traceId+" | " + jsonResponse + "]", LogType.PROVIDER_HUB);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute: traceID:"+traceId+" [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				String data = "";
				if (x.containsKey("data") && x.get("data") != null)
					data = x.get("data").toString();
				
				FileLogger.log(">> Execute: traceId: "+traceId+" Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.PROVIDER_HUB);
				
				execContractReg.setReason(cthCode+" - "+ cthMessage);
				
				if ("000".equals(cthCode)) {
					JSONObject dataObject = (JSONObject) new JSONParser().parse(data);
					
					if (dataObject.containsKey("linkId"))
						execContractReg.setLinkId(dataObject.get("linkId").toString());					
					if (dataObject.containsKey("customerName"))
						execContractReg.setCustomerName(dataObject.get("customerName").toString());
					if (dataObject.containsKey("address")) 
						execContractReg.setAddress(dataObject.get("address").toString());
					if (dataObject.containsKey("evnName"))
						execContractReg.setProductId(dataObject.get("evnName").toString());
					
					execContractReg.setCode(Suggest.SUCCESS);
					
					execContractReg.setReason("Liên kết thành công");
					return Suggest.SUCCESS;
				} 
				else if ("616".equals(cthCode)) {
					execContractReg.setCode(Suggest.WAITING_INQUIRY);
					execContractReg.setReason("Đang xử lý liên kết");
					return Suggest.WAITING_INQUIRY;
				}
				else if ("617".equals(cthCode)) {
					execContractReg.setCode(Suggest.FAIL);
					execContractReg.setReason("Liên kết thất bại");
					return Suggest.FAIL;
				}
				else if ("618".equals(cthCode)) {
					execContractReg.setCode(Suggest.FAIL);
					execContractReg.setReason("Không tồn tại mã khách hàng");
					return Suggest.FAIL;
				}
				else if ("603".equals(cthCode)) {
					execContractReg.setCode(Suggest.FAIL);
					execContractReg.setReason("Liên kết thất bại");
					return Suggest.FAIL;
				} 
				else {
					execContractReg.setReason("Có lỗi xảy ra");
					return Suggest.PENDING;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.PROVIDER_HUB);
		}

		return result;
	}
	
	public static String sendUnRegisterProviderHub(ExecContractReg execContractReg) {
		String result	= Suggest.SYSTEM_BUSY;
		
		try {

			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL + "/electric-data/unRegister");
			
			String body  = "{\"linkId\":\"" + execContractReg.getContractReg().getLinkId() +"\"}";
			String traceId = execContractReg.getRequestId();
			FileLogger.log(">> Execute Request: [traceId: "+traceId+" | " + body + "]", LogType.PROVIDER_HUB);
			
			
			ClientResponse response = null;
			try {
				
				response = webResource.header("traceId", traceId)
							.type("application/json;charset=UTF-8")
							.post(ClientResponse.class, body);
			} catch (Exception e) {
				response = null;
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}

			if (response == null) {
				// ALERT
				FileLogger.log(">> Execute: traceId:"+traceId+" [Lỗi kết nối: response == null]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute response traceId: "+traceId+" [traceId: "+traceId+" | " + jsonResponse + "]", LogType.PROVIDER_HUB);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute: traceID:"+traceId+" [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				
				FileLogger.log(">> Execute: traceId: "+traceId+" Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.PROVIDER_HUB);
				
				execContractReg.setReason(cthCode+" - "+ cthMessage);
				
				if ("000".equals(cthCode)) {
					execContractReg.setCode(Suggest.SUCCESS);
					return Suggest.SUCCESS;
				}else if ("603".equals(cthCode)) {
					execContractReg.setCode(Suggest.FAIL);
					return Suggest.FAIL;
				} else {
					return Suggest.PENDING;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.PROVIDER_HUB);
		}

		return result;
	}
	
	public static String sendInquiryProviderHub(ExecContractReg execContractReg) {
		String result	= Suggest.SYSTEM_BUSY;
		
		try {

			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL + "/electric-data/inquiry");
			
			String body  = "{\"customerId\":\"" + execContractReg.getContractReg().getContractId() +"\"}";
			String traceId = execContractReg.getRequestId();
			FileLogger.log(">> Execute Request sendInquiryProviderHub: [traceId: "+traceId+" | " + body + "]", LogType.PROVIDER_HUB);
			
			
			ClientResponse response = null;
			try {
				
				response = webResource.header("traceId", traceId)
							.type("application/json;charset=UTF-8")
							.post(ClientResponse.class, body);
			} catch (Exception e) {
				response = null;
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}

			if (response == null) {
				// ALERT
				FileLogger.log(">> Execute sendInquiryProviderHub: traceId:"+traceId+" [Lỗi kết nối: response == null]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute response sendInquiryProviderHub traceId: "+traceId+" [traceId: "+traceId+" | " + jsonResponse + "]", LogType.PROVIDER_HUB);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute sendInquiryProviderHub: traceID:"+traceId+" [Lỗi kết nối]", LogType.PROVIDER_HUB);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				String data = "";
				if (x.containsKey("data") && x.get("data") != null)
					data = x.get("data").toString();
				
				FileLogger.log(">> Execute sendInquiryProviderHub: traceId: "+traceId+" Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.PROVIDER_HUB);
				
				execContractReg.setReason(cthCode+" - "+ cthMessage);
				
				if ("000".equals(cthCode)) {
					JSONObject dataObject = (JSONObject) new JSONParser().parse(data);
					
					if (dataObject.containsKey("linkId"))
						execContractReg.setLinkId(dataObject.get("linkId").toString());	
					if (dataObject.containsKey("customerName"))
						execContractReg.setCustomerName(dataObject.get("customerName").toString());
					if (dataObject.containsKey("address")) 
						execContractReg.setAddress(dataObject.get("address").toString());
					if (dataObject.containsKey("evnName"))
						execContractReg.setProductId(dataObject.get("evnName").toString());
					
					execContractReg.setReason("Liên kết thành công");
					execContractReg.setCode(Suggest.SUCCESS);
					return Suggest.SUCCESS;
				}else if ("603".equals(cthCode)) {
					
					execContractReg.setReason("Liên kết thất bại");
					execContractReg.setCode(Suggest.FAIL);
					return Suggest.FAIL;
				} else {
					
					execContractReg.setReason("Có lỗi xảy ra");
					return Suggest.PENDING;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.PROVIDER_HUB);
		}

		return result;
	}
	
	
	public static void main(String[] args) {
		
//		ExecPaymentAuto execPaymentAutos = new ExecPaymentAuto();
//		execPaymentAutos.setOrderId("TNV9687200001729053612944");
//		execPaymentAutos.setStatus("SUCC");
//		
//		System.out.println("Staus: "+ sendMailProviderHub(execPaymentAutos));
		
		StringBuilder sb1 = new StringBuilder();
		sb1.append("⚠️ *THANH TOÁN TỰ ĐỘNG PENDING* ⚠️\n");
		sb1.append(String.format("`%s: %s`\n", getAlignedString("Đại lý", 15), getAlignedString("ThuongDVL", 18)));
		sb1.append(String.format("`%s: %s`\n", getAlignedString("Mã đơn hàng",15), getAlignedString("123456789456123456789",18)));
		sb1.append(String.format("`%s: %s`\n", getAlignedString("Lượng pending",15), getAlignedString("2/13",18)));
		
		StringBuilder sb2 = new StringBuilder();
		sb2.append("⚠️ TRUY VẤN TỰ ĐỘNG PENDING ⚠️\n");
		sb2.append(String.format("`%s: %s`\n", Commons.getAlignedString("Đại lý", 15), Commons.getAlignedString("ThuongDVL", 18)));
		sb2.append(String.format("`%s: %s`\n", Commons.getAlignedString("Mã đơn hàng",15), Commons.getAlignedString("123456789456123456789",18)));
		sb2.append(String.format("`%s: %s`\n", Commons.getAlignedString("Lượng pending",15), Commons.getAlignedString("2/13",18)));
		
		StringBuilder sb3 = new StringBuilder();
		sb3.append("🆘💰CẢNH BÁO SỐ DƯ KHÔNG ĐỦ 💰🆘\n");
		sb3.append(String.format("`%s: %s`\n", Commons.getAlignedString("Đại lý", 15), Commons.getAlignedString("ThuongDVL", 18)));
		sb3.append(String.format("`%s: %s`\n", Commons.getAlignedString("Mã đơn hàng",15), Commons.getAlignedString("123456789456123456789",18)));
		sb3.append(String.format("`%s: %s`\n", Commons.getAlignedString("Tiền cần thanh toán",15), Commons.getAlignedString(String.valueOf(1200000),18)));
		sb3.append(String.format("`%s: %s`\n", Commons.getAlignedString("Số dư hiện tại",15), Commons.getAlignedString(String.valueOf(100000),18)));
		sb3.append(String.format("`%s: %s`\n", Commons.getAlignedString("Tiền cần nạp thêm",15), Commons.getAlignedString(String.valueOf(20000),18)));
	
		System.out.println("Staus: "+ sendTelegramProviderHub(new Telegram(2, 26, sb1.toString())));
		System.out.println("Staus: "+ sendTelegramProviderHub(new Telegram(2, 26, sb2.toString())));
		System.out.println("Staus: "+ sendTelegramProviderHub(new Telegram(2, 26, sb3.toString())));
		
		
	}
	
	private static String getAlignedString(String text, int size) {
		if (text != null && !text.trim().isEmpty()) {
			text = text.trim();
			if (text.length() >= size) {
				return text;
			}
			return text.concat(new String(new char[size - text.length()]));
		}
		return new String(new char[size]);
	}

}

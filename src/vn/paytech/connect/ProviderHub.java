package vn.paytech.connect;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.entities.ExecPaymentAuto;
import vn.paytech.utilities.FileLogger;
import vn.paytech.utilities.TypeReconcileFomat;

public class ProviderHub {
	
	public static String sendMailProviderHub(ExecPaymentAuto execPaymentAutos) {
		String result	= Suggest.SYSTEM_BUSY;
		
		String type = TypeReconcileFomat.getTypeByStatus(execPaymentAutos.getStatus());
        if ("INVALID".equals(type)) {
            FileLogger.log(">> Execute: " + execPaymentAutos.getOrderId() + " [Trạng thái không hợp lệ]", LogType.MAIN);
            return Suggest.INVALID;
        }
		
		try {

			Client client = Client.create();
			client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
			WebResource webResource = client.resource(MainConfig.PROVIDER_HUB_URL);
			
			String body = "{\"orderId\":\"" + execPaymentAutos.getOrderId() + "\", \"type\":\""+type+"\"}";
			String traceId = execPaymentAutos.getRequestId();
			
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
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" [Lỗi kết nối]", LogType.MAIN);
				return Suggest.PENDING;
			}

			String jsonResponse = response.getEntity(String.class);
			FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" [traceId: "+traceId+" | " + jsonResponse + "]", LogType.MAIN);
			if (response.getStatus() != 200) {
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" [Lỗi kết nối]", LogType.MAIN);
				return Suggest.PENDING;

			} else {
				JSONObject x = (JSONObject) new JSONParser().parse(jsonResponse);
				String cthCode = "";
				if (x.containsKey("status"))
					cthCode = x.get("status").toString();
				String cthMessage = "";
				if (x.containsKey("message"))
					cthMessage = x.get("message").toString();
				
				FileLogger.log(">> Execute: "+execPaymentAutos.getOrderId()+" Status:[{" + cthCode + "}], Mesage: [{" + cthMessage + "}]", LogType.MAIN);
				
				if ("000".equals(cthCode)) {
					return Suggest.SUCCESS;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			FileLogger.log(e.getStackTrace(), LogType.MAIN);
		}

		return result;
	}
	
	public static void main(String[] args) {
		
		ExecPaymentAuto execPaymentAutos = new ExecPaymentAuto();
		execPaymentAutos.setOrderId("TNV9687200001729053612944");
		execPaymentAutos.setStatus("SUCC");
		
		System.out.println("Staus: "+ sendMailProviderHub(execPaymentAutos));
		
		
	}

}

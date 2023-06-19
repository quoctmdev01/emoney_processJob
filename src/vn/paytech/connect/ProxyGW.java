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
import vn.paytech.commons.LogType;
import vn.paytech.commons.Suggest;
import vn.paytech.config.MainConfig;
import vn.paytech.entities.Execution;
import vn.paytech.entities.Resource;
import vn.paytech.utilities.Commons;
import vn.paytech.utilities.FileLogger;

/**
 * @author Admin
 *
 */
public class ProxyGW {
	
	public static String notifyBalance(Execution exec) {
		String result	 = Suggest.SYSTEM_BUSY;
		String requestId = Commons.getUUID();
		//
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.PROXY_GW_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.URL_PROXY_GW);
		//	-----------------------------------		
		ClientResponse response = null;
		try {
			MultivaluedMapImpl values = new MultivaluedMapImpl();
			Resource res = exec.getResource();
			
			values.add("mappingId", 		res.getMappingId());
			values.add("accountNumber", 	res.getAccountNumber());
			values.add("accountName", 		res.getAccountName());	
			values.add("issuerId",			res.getIssuerId());
			values.add("issuerName",		res.getIssuerName());
			
			values.add("type",				res.getType());
			values.add("amount",			res.getAmount());
			values.add("transactionId",    	exec.getExecutionPayment().getRequestId());
			values.add("receiveTime",		getTimeNow());			
			values.add("checksum",			"paytechnumberone");
			
			response = webResource	.header("requestId", 		requestId)
									.header("accountId", 		exec.getExecutionPayment().getAccountId())
									.header("partnerId", 		exec.getExecutionPayment().getPartnerId())
									.header("requestTime", 		getTimeNow())
									.header("channel", 			"teller_v2")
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
			String 	code 		= x.get("status").toString();
			String	message		= x.get("message").toString();
			//String	reason		= x.get("data").toString();
			
			System.out.println(">> status: " + code);
			System.out.println(">> Message: " + message);
			//System.out.println(">> Reason: " + reason);
			
			switch (code) {
			case "000":
				result = Suggest.SUCCESS;
				break;
			case "501":
				result = Suggest.PENDING;
				break;
			case "009":
				result = Suggest.SYSTEM_BUSY;
				break;
			case "3001":
				result = Suggest.FAIL;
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

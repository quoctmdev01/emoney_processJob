package vn.paytech.processors.mypoint;

import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import sun.misc.BASE64Encoder;
import vn.paytech.commons.ErrorCode.StatusReward;
import vn.paytech.commons.LogType;
import vn.paytech.config.MainConfig;
import vn.paytech.dao.MyPointRewardDAO;
import vn.paytech.entities.MyPointReward;
import vn.paytech.processors.MainProcessor;
import vn.paytech.utilities.DateTimeTool;
import vn.paytech.utilities.FileLogger;

public class RewardProcessor extends Thread {
	private static RewardProcessor _shareInstance = null;

	public static RewardProcessor shareInstance() {
		if (_shareInstance == null)
			new RewardProcessor();
		return _shareInstance;
	}

	public RewardProcessor() {
		_shareInstance = this;
	}

	public static long last_time_scanned = 0;

	public void run() {

		FileLogger.debug("-------------------------------------------------------");
		FileLogger.debug(">> RewardProcessor is starting up ...");
		while (MainProcessor.isRunning) {
			try {
				Thread.sleep(1000);
				if ((new Date()).getTime() - last_time_scanned > MainConfig.TIME_RELOAD_REWARD * 1000) {
					last_time_scanned = (new Date()).getTime();
					boolean isStart = DateTimeTool.isStartRewardMypoint();
					if (MainConfig.ALLOW_REWARD_PROCESSOR != 1 || !isStart)
						continue;
					//
					ArrayList<MyPointReward> myPointRewards = MyPointRewardDAO.getMyPointRewards();
					Hashtable<String, String> TEMP = new Hashtable<String, String>();
					int number_rounds = 0;
					while (myPointRewards.size() > 0) {

						if (number_rounds >= MainConfig.MAX_ROUND_REWARD_PROCESS)
							myPointRewards.clear();
						else
							number_rounds++;
						if (MainProcessor.isRunning == false)
							break;
						//
						int i = 0;
						for (MyPointReward reward : myPointRewards) {
							if(i >= MainConfig.MAX_THREAD_REWARD_PROCESS) break;
							if(TEMP.containsKey(reward.getTransactionId())) continue;
							
							long totalAmount = MyPointRewardDAO.sumAmount(StatusReward.SUC.name());
							// kiem tra han muc tra KM
							if (totalAmount+reward.getAmount() > MainConfig.LIMIT_AMOUNT) {
								reward.setStatus(StatusReward.FAIL.name());
								reward.setReason("Vượt hạn mức trả thưởng");
							}else {
								// Call api mypoint
								reward = callApiMypoint(reward);
							}

							//Update data table [MyPointReward]
							MyPointRewardDAO.updateMyPointReward(reward);
							
							TEMP.put(reward.getTransactionId(), "1");
							i++;
						}
						//
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				FileLogger.log(e, LogType.ERROR);
			}
		}
		FileLogger.debug(">> RewardProcessor was stoped working ...");
		FileLogger.debug("-------------------------------------------------------");
	}
	
	public MyPointReward callApiMypoint(MyPointReward reward) throws ParseException {
		Client client = Client.create();
		client.setConnectTimeout(MainConfig.MYPOINT_TIMEOUT * 1000);
		WebResource webResource = client.resource(MainConfig.MYPOINT_URL);
		String body 	=	body(reward);
		ClientResponse response = null;
		try {
			response = webResource	.header("Authorization", "Basic "+authStringEnc())
									.type("application/json;charset=UTF-8")
									.post(ClientResponse.class, body);
		} 
		catch (Exception e) {
			response = null;
			e.printStackTrace();
			FileLogger.log(e, LogType.ERROR);					
		}
		
		if (response == null) {
			reward.setStatus(StatusReward.PEN.name());
			reward.setRetry(reward.getRetry()+1);
			reward.setReason("Lỗi kết nối");
			return reward;
		}
		
		String	jsonResponse	= response.getEntity(String.class);
		System.out.println(jsonResponse);
		JSONObject jsonObj = (JSONObject) new JSONParser().parse(jsonResponse);
		
		switch (response.getStatus()) {
		case 200:
			reward.setStatus(StatusReward.SUC.name());
			reward.setData(jsonResponse);
			reward.setReason("Thành công");
			break;
		case 400:
			reward.setStatus(StatusReward.PEN.name());
			reward.setData(jsonResponse);
			reward.setReason(jsonObj.get("error_message").toString());
			reward.setRetry(reward.getRetry()+1);
			break;
		default:
			reward.setData(jsonResponse);
			reward.setReason(jsonObj.get("error_message").toString());
			
			if (reward.getRetry()>=5) {
				reward.setStatus(StatusReward.FAIL.name());
			}else {
				reward.setStatus(StatusReward.PEN.name());
				reward.setRetry(reward.getRetry()+1);
			}
			
			break;
		}
		return reward;
	}
	
	public String body(MyPointReward reward) {
		return new MypointRequest(reward).toString();
	}
	
	public String authStringEnc() {
		String authString = MainConfig.MYPOINT_API_USER + ":" + MainConfig.MYPOINT_API_PASS;
		return new BASE64Encoder().encode(authString.getBytes());
	}
}

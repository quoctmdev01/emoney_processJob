package vn.paytech.utilities;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;


public class TypeReconcileFomat {
	
private static Map<String, Function<String, String>> strategyMap = new LinkedHashMap<>();
	
	static {
		strategyMap.put("REA", TypeReconcileFomat ::feeType);
		strategyMap.put("SUC", TypeReconcileFomat ::reconcileType);
	}
	
	private static String feeType(String status) {
		return "FEE";
	}
	
	private static String reconcileType(String status) {
		return "RECONCILE";
	}
	
    public static String getTypeByStatus(String status) {
        // Lọc và lấy strategy dựa trên status
        Map.Entry<String, Function<String, String>> strategy = strategyMap.entrySet()
                .stream()
                .filter(entry -> status.equals(entry.getKey()))
                .findFirst()
                .orElse(null);

        if (strategy != null) {
            return strategy.getValue().apply(status);
        } else {
            // Xử lý khi không tìm thấy strategy phù hợp
            return "INVALID";
        }
    }

}

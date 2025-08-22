import java.util.*;

public class CardBinCache {
    private final Map<String, String> binToNetworkMap;
    private final int maxLength;
    
    public CardBinCache(List<Map<String, String>> cardBinData) {
        this.binToNetworkMap = new HashMap<>();
        this.maxLength = findMaxLength(cardBinData);
        buildCache(cardBinData);
    }
    
    private int findMaxLength(List<Map<String, String>> cardBinData) {
        int max = 0;
        for (Map<String, String> data : cardBinData) {
            String cardStartingNo = data.get("card_starting_no");
            if (cardStartingNo.contains(",")) {
                String[] range = cardStartingNo.split(",");
                max = Math.max(max, Math.max(range[0].length(), range[1].length()));
            } else {
                max = Math.max(max, cardStartingNo.length());
            }
        }
        return max;
    }
    
    private void buildCache(List<Map<String, String>> cardBinData) {
        for (Map<String, String> data : cardBinData) {
            String cardStartingNo = data.get("card_starting_no");
            String network = data.get("network");
            
            if (cardStartingNo.contains(",")) {
                String[] range = cardStartingNo.split(",");
                String startStr = range[0];
                String endStr = range[1];
                
                String paddedStart = startStr + "0".repeat(maxLength - startStr.length());
                String paddedEnd = endStr + "0".repeat(maxLength - endStr.length());
                
                long start = Long.parseLong(paddedStart);
                long end = Long.parseLong(paddedEnd);
                
                for (long i = start; i <= end; i++) {
                    binToNetworkMap.put(String.valueOf(i), network);
                }
            } else {
				String paddedKey = cardStartingNo + "0".repeat(maxLength - cardStartingNo.length());
                binToNetworkMap.put(paddedKey, network);
            }
        }
    }
    
    public String getNetwork(String cardNo) {
        if (cardNo == null || cardNo.length() < maxLength) {
            return "Unknown";
        }
        
        String prefix = cardNo.substring(0, maxLength);
        return binToNetworkMap.getOrDefault(prefix, "Unknown");
    }
}
package com.qube.piprapay_tool.Api;
import com.qube.piprapay_tool.Model.SmsItem;
import org.json.*;
import java.util.*;
public final class SmsReceipts {
    private SmsReceipts() {}
    public static Set<String> confirmed(JSONObject response, List<SmsItem> sent) throws JSONException {
        Set<String> ids = new HashSet<>();
        if (!response.optBoolean("status", false)) return ids;
        JSONArray results = response.optJSONArray("results");
        if (results == null) return ids;
        for (int i = 0; i < results.length(); i++) {
            JSONObject receipt = results.getJSONObject(i);
            String status = receipt.optString("status");
            if (!Arrays.asList("accepted", "duplicate", "error").contains(status)) continue;
            for (SmsItem item : sent) {
                if (item.getId().equals(receipt.optString("id"))) ids.add(item.getId());
            }
        }
        return ids;
    }
}

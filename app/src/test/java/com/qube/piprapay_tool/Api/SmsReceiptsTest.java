package com.qube.piprapay_tool.Api;
import org.junit.Test;
import static org.junit.Assert.*;
import org.json.JSONObject;
import com.qube.piprapay_tool.Model.SmsItem;
import java.util.*;
public class SmsReceiptsTest {
    private List<SmsItem> sent = Arrays.asList(new SmsItem("1","bkash","sms","1","1"), new SmsItem("2","bkash","sms","1","2"));
    @Test public void rejectsNegativeOrMissingReceipt() throws Exception {
        assertTrue(SmsReceipts.confirmed(new JSONObject("{status:false,results:[{id:'1',status:'accepted'}]}"),sent).isEmpty());
        assertTrue(SmsReceipts.confirmed(new JSONObject("{status:true}"),sent).isEmpty());
    }
    @Test public void partialBatchOnlyAcknowledgesMatchingIds() throws Exception {
        Set<String> ids=SmsReceipts.confirmed(new JSONObject("{status:true,results:[{id:'1',status:'accepted'},{id:'2',status:'retry'},{id:'3',status:'accepted'}]}"),sent);
        assertEquals(Collections.singleton("1"),ids);
        List<String> queue=new ArrayList<>(Arrays.asList("1","2","3"));queue.removeAll(ids);
        assertEquals(Arrays.asList("2","3"),queue);
    }
    @Test public void duplicateAndStoredRejectionAreFinalReceipts() throws Exception {
        assertEquals(2,SmsReceipts.confirmed(new JSONObject("{status:true,results:[{id:'1',status:'duplicate'},{id:'2',status:'error'}]}"),sent).size());
    }
}

package com.cf.visitor.services.integration;

import com.alibaba.fastjson.JSON;
import com.aliyun.dingtalkcalendar_1_0.models.CreateEventHeaders;
import com.aliyun.dingtalkcalendar_1_0.models.CreateEventRequest;
import com.aliyun.dingtalkcalendar_1_0.models.CreateEventResponse;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.cf.support.utils.SpringUtils;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiV2UserGetRequest;
import com.dingtalk.api.response.OapiV2UserGetResponse;
import com.taobao.api.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
public class DingFacadeClient {

    //生产环境访问钉钉push消息群
    private static final String DING_TALK_RESERVE_URL = "https://oapi.dingtalk.com/robot/send?access_token=93016b57d6270022b1151318aca00323653b99fd004591e61c0af8b252980503";

    private static ThreadPoolExecutor executorService = new ThreadPoolExecutor(1, 1,
            1L, TimeUnit.MINUTES,
            new ArrayBlockingQueue<>(10),
            new ThreadPoolExecutor.DiscardPolicy());

    /**
     * 创建日程 接口文档：https://open.dingtalk.com/document/orgapp-server/create-event
     * @param userId
     * @param title
     * @param desc
     * @param startDate
     * @param endDate
     * @throws Exception
     */
    public static void createCalendars(String userId,String title, String desc, Date startDate, Date endDate) throws Exception {
        com.aliyun.dingtalkcalendar_1_0.Client client = createClient();

        String accessToken = getAccessToken();
//        getUserId(accessToken);
        CreateEventHeaders createEventHeaders = new CreateEventHeaders();
        createEventHeaders.xAcsDingtalkAccessToken = accessToken;
        CreateEventRequest.CreateEventRequestReminders reminders0 = new CreateEventRequest.CreateEventRequestReminders()
                .setMethod("dingtalk")
                .setMinutes(30);
        CreateEventRequest.CreateEventRequestLocation location = new CreateEventRequest.CreateEventRequestLocation()
                .setDisplayName("产品楼一楼大厅");


//        Date startDate = DateUtils.parseDate("2022-08-22 16:15:16", "yyyy-MM-dd HH:mm:ss");
        String startTime = DateFormatUtils.format(startDate, "yyyy-MM-dd'T'HH:mm:ssXXX");

//        Date endDate = DateUtils.parseDate("2022-08-22 16:15:16", "yyyy-MM-dd HH:mm:ss");
        String endTime = DateFormatUtils.format(endDate, "yyyy-MM-dd'T'HH:mm:ssXXX");


        CreateEventRequest.CreateEventRequestEnd end = new CreateEventRequest.CreateEventRequestEnd()
//                .setDate("2022-08-18");
//                .setDateTime("2022-08-22T13:45:30+08:00")
                .setDateTime(endTime)
                .setTimeZone("Asia/Shanghai");
        CreateEventRequest.CreateEventRequestStart start = new CreateEventRequest.CreateEventRequestStart()
//                .setDate("2022-08-18");
                .setDateTime(startTime)
                .setTimeZone("Asia/Shanghai");
        CreateEventRequest createEventRequest = new CreateEventRequest()
                .setSummary(title)
                .setDescription(desc)
                .setStart(start)
                .setEnd(end)
                .setIsAllDay(false)
                .setLocation(location)
                .setReminders(java.util.Arrays.asList(
                        reminders0
                ));
        CreateEventResponse eventWithOptions = client.createEventWithOptions(userId, "primary", createEventRequest, createEventHeaders, new RuntimeOptions());
        //{"body":{"attendees":[{"displayName":"魏慧","id":"iPHPekNiPTr07WO9WnHGPrngiEiE","isOptional":false,"responseStatus":"accepted","self":true}],"createTime":"2022-08-22T06:47:54Z","description":"日程描述333","end":{"dateTime":"2022-08-22T13:45:30+08:00","timeZone":"Asia/Shanghai"},"id":"WHMwbW9SRHNRN0dqbjhVbmY2RmRYQT09","isAllDay":false,"location":{"displayName":"产品楼一楼"},"organizer":{"displayName":"魏慧","id":"iPHPekNiPTr07WO9WnHGPrngiEiE","self":true},"reminders":[{"method":"dingtalk","minutes":"30"}],"start":{"dateTime":"2022-08-22T13:30:30+08:00","timeZone":"Asia/Shanghai"},"summary":"日程标题22","updateTime":"2022-08-22T06:47:54Z"},"headers":{"access-control-allow-origin":"*","date":"Mon, 22 Aug 2022 06:47:54 GMT","server":"DingTalk/1.0.0","access-control-max-age":"172800","transfer-encoding":"chunked","x-acs-request-id":"D140B9E9-4EEC-7C23-80A4-73378DEA68DD","access-control-allow-headers":"X-Requested-With, X-Sequence, _aop_secret, _aop_signature, x-acs-dingtalk-access-token","connection":"keep-alive","content-security-policy-report-only":"default-src 'self';style-src 'self' 'unsafe-inline' dev.g.alicdn.com g.alicdn.com at.alicdn.com *.test.youku.com *.taobao.net webapi.amap.com;script-src 'report-sample' 'self' 'unsafe-eval' 'unsafe-inline' *.dingtalk.com *.cnzz.com *.alicdn.com market.wapa.taobao.com g.alicdn.com dev.g.alicdn.com ynuf.alipay.com log.mmstat.com s.tbcdn.cn vip.laiwang.com wswukong.laiwang.com local.alipcsec.com:6691 *.taobao.net cfd.aliyun.com restapi.amap.com webapi.amap.com retcode.alicdn.com cfall.aliyun.com gw.alipayobjects.com ynuf.aliapp.org;connect-src 'self' *.dingtalk.com wss://*.dingtalk.com ynuf.alipay.com dev.g.alicdn.com g.alicdn.com retcode.taobao.com dingtalk-cspase-sh.oss-cn-shanghai.aliyuncs.com dingtalk-cspase-sz.oss-cn-shenzhen.aliyuncs.com arms-retcode.aliyuncs.com arms-retcode.aliyuncs.com ynuf.aliapp.org px-intl.ucweb.com px.ucweb.com gm.mmstat.com preview-lippi-space-zjk.oss-accelerate.aliyuncs.com wgo.mmstat.com wss://alidocs-body.oss-accelerate.aliyuncs.com wss://pre-collab.dingtalk.com;frame-src 'self' h5.m.taobao.com qiye.aliyun.com log.laiwang.com dev.g.alicdn.com g.alicdn.com login.dingtalk.com login2.dingtalk.com *.dingtalk.com mailsso.mxhichina.com wvjbscheme: alipaybridge: alipaymonitor: mmstat.alicdn.com res.mmstat.com ynuf.aliapp.org alidocs.oss-cn-zhangjiakou.aliyuncs.com;font-src 'self' at.alicdn.com dev.g.alicdn.com g.alicdn.com data: *.taobao.net i.alicdn.com;img-src 'self' data: http: fourier.taobao.com *.dingtalk.com *.aliimg.com *.alicdn.com *.mmstat.com ynuf.alipay.com arms-retcode.aliyuncs.com pin.aliyun.com fourier.alibaba.com retcode.taobao.com *.cnzz.com dingtalk-cspase-sh.oss-cn-shanghai.aliyuncs.com dingtalk-cspase-sz.oss-cn-shenzhen.aliyuncs.com restapi.amap.com kcart.alipay.com preview-lippi-space-zjk.oss-cn-zhangjiakou.aliyuncs.com px-intl.ucweb.com px.ucweb.com alidocs.oss-cn-zhangjiakou.aliyuncs.com;media-src 'self' *.dingtalk.com cloud.video.taobao.com videocdn.taobao.com tbm-auth.alicdn.com dev.g.alicdn.com g.alicdn.com;report-uri https://csp.dingtalk.com/csp;","content-type":"application/json","access-control-allow-methods":"POST, GET, OPTIONS, PUT, DELETE","x-acs-trace-id":"97f98d2f26c73a623611f15c466d1969"}}
    }

    /**
     * 预约通知
     * @param content
     */
    public static void reservePush(String content) {
        try {
            Thread.sleep(1000);
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    alarm(content);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            log.info("ding_test_msg_body_thread_err:{}", e.getMessage());
        }
    }

    private static void alarm(String content) {
        // TODO:钉钉去掉,reserve前缀
        String keyWord = "reserve";
        String url = DING_TALK_RESERVE_URL;
        String profile = SpringUtils.getActiveProfile();
        if (!"prod".equals(profile)) {
            //非生产环境通知测试报警钉钉群
            url = "https://oapi.dingtalk.com/robot/send?access_token=6533e4b00a2b75910f0f29649a15950de966a6ae71da1fdca1afe5694331f77d";
            keyWord = "reserve";
        }

        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-Type", "application/json");
        Map<String, Object> resultMap = new HashMap<>(2);
        Map<String, String> contentMap = new HashMap<>(1);
        contentMap.put("content", keyWord + "\n" + content);
        resultMap.put("text", contentMap);
        resultMap.put("msgtype", "text");
        String jsonString = JSON.toJSONString(resultMap);
        StringEntity requestEntity = new StringEntity(jsonString, "utf-8");
        httpPost.setEntity(requestEntity);
        HttpResponse httpResponse;
        try {
            httpResponse = client.execute(httpPost);
            EntityUtils.toString(httpResponse.getEntity());
            log.info("ding_test_msg_body:{}", httpResponse.getEntity().toString());
        } catch (IOException e) {
            log.error("调用钉钉警告出错", e);
        }
    }

    /**
     * 使用 Token 初始化账号Client
     *
     * @return Client
     * @throws Exception
     */
    private static com.aliyun.dingtalkcalendar_1_0.Client createClient() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        return new com.aliyun.dingtalkcalendar_1_0.Client(config);
    }

    private static com.aliyun.dingtalkoauth2_1_0.Client createClient2() throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        return new com.aliyun.dingtalkoauth2_1_0.Client(config);
    }

    private static String getAccessToken() throws Exception {
        com.aliyun.dingtalkoauth2_1_0.Client client = createClient2();
        GetAccessTokenRequest getAccessTokenRequest = new GetAccessTokenRequest()
                .setAppKey("dingx25aypmdzwnxuqhf")
                .setAppSecret("LejChUuUSbwqe0n09mNmc81EmkjMhltecn4fwkD_AV7rV6_K8B9_VLcFMW-0mB1S");
        GetAccessTokenResponse accessToken = client.getAccessToken(getAccessTokenRequest);
        return accessToken.getBody().accessToken;
    }

    private static String getUserId(String accessToken) throws ApiException {
        DingTalkClient client = new DefaultDingTalkClient("https://oapi.dingtalk.com/topapi/v2/user/get");
        OapiV2UserGetRequest req = new OapiV2UserGetRequest();
        req.setUserid("CFDL13967");

        OapiV2UserGetResponse rsp = client.execute(req, accessToken);
        System.out.println(rsp.getBody());
        return null;
    }

    public static void main(String[] args_) throws Exception {
        com.aliyun.dingtalkcalendar_1_0.Client client = createClient();

        String accessToken = getAccessToken();
//        getUserId(accessToken);
        CreateEventHeaders createEventHeaders = new CreateEventHeaders();
        createEventHeaders.xAcsDingtalkAccessToken = accessToken;
        CreateEventRequest.CreateEventRequestReminders reminders0 = new CreateEventRequest.CreateEventRequestReminders()
                .setMethod("dingtalk")
                .setMinutes(30);
        CreateEventRequest.CreateEventRequestLocation location = new CreateEventRequest.CreateEventRequestLocation()
                .setDisplayName("产品楼一楼");
        Date startDate = DateUtils.parseDate("2022-08-22 16:15:16", "yyyy-MM-dd HH:mm:ss");
        String startTime = DateFormatUtils.format(startDate, "yyyy-MM-dd'T'HH:mm:ssXXX");
        System.out.println(startTime);

        CreateEventRequest.CreateEventRequestEnd end = new CreateEventRequest.CreateEventRequestEnd()
//                .setDate("2022-08-18");
                .setDateTime("2022-08-22T16:45:30+08:00")
                .setTimeZone("Asia/Shanghai");
        CreateEventRequest.CreateEventRequestStart start = new CreateEventRequest.CreateEventRequestStart()
//                .setDate("2022-08-18");
                .setDateTime(startTime)
                .setTimeZone("Asia/Shanghai");
        CreateEventRequest createEventRequest = new CreateEventRequest()
                .setSummary("日程标题22")
                .setDescription("日程描述333")
                .setStart(start)
                .setEnd(end)
                .setIsAllDay(false)
                .setLocation(location)
                .setReminders(java.util.Arrays.asList(
                        reminders0
                ));
        try {
            CreateEventResponse eventWithOptions = client.createEventWithOptions("iPHPekNiPTr07WO9WnHGPrngiEiE", "primary", createEventRequest, createEventHeaders, new RuntimeOptions());
            //{"body":{"attendees":[{"displayName":"魏慧","id":"iPHPekNiPTr07WO9WnHGPrngiEiE","isOptional":false,"responseStatus":"accepted","self":true}],"createTime":"2022-08-22T06:47:54Z","description":"日程描述333","end":{"dateTime":"2022-08-22T13:45:30+08:00","timeZone":"Asia/Shanghai"},"id":"WHMwbW9SRHNRN0dqbjhVbmY2RmRYQT09","isAllDay":false,"location":{"displayName":"产品楼一楼"},"organizer":{"displayName":"魏慧","id":"iPHPekNiPTr07WO9WnHGPrngiEiE","self":true},"reminders":[{"method":"dingtalk","minutes":"30"}],"start":{"dateTime":"2022-08-22T13:30:30+08:00","timeZone":"Asia/Shanghai"},"summary":"日程标题22","updateTime":"2022-08-22T06:47:54Z"},"headers":{"access-control-allow-origin":"*","date":"Mon, 22 Aug 2022 06:47:54 GMT","server":"DingTalk/1.0.0","access-control-max-age":"172800","transfer-encoding":"chunked","x-acs-request-id":"D140B9E9-4EEC-7C23-80A4-73378DEA68DD","access-control-allow-headers":"X-Requested-With, X-Sequence, _aop_secret, _aop_signature, x-acs-dingtalk-access-token","connection":"keep-alive","content-security-policy-report-only":"default-src 'self';style-src 'self' 'unsafe-inline' dev.g.alicdn.com g.alicdn.com at.alicdn.com *.test.youku.com *.taobao.net webapi.amap.com;script-src 'report-sample' 'self' 'unsafe-eval' 'unsafe-inline' *.dingtalk.com *.cnzz.com *.alicdn.com market.wapa.taobao.com g.alicdn.com dev.g.alicdn.com ynuf.alipay.com log.mmstat.com s.tbcdn.cn vip.laiwang.com wswukong.laiwang.com local.alipcsec.com:6691 *.taobao.net cfd.aliyun.com restapi.amap.com webapi.amap.com retcode.alicdn.com cfall.aliyun.com gw.alipayobjects.com ynuf.aliapp.org;connect-src 'self' *.dingtalk.com wss://*.dingtalk.com ynuf.alipay.com dev.g.alicdn.com g.alicdn.com retcode.taobao.com dingtalk-cspase-sh.oss-cn-shanghai.aliyuncs.com dingtalk-cspase-sz.oss-cn-shenzhen.aliyuncs.com arms-retcode.aliyuncs.com arms-retcode.aliyuncs.com ynuf.aliapp.org px-intl.ucweb.com px.ucweb.com gm.mmstat.com preview-lippi-space-zjk.oss-accelerate.aliyuncs.com wgo.mmstat.com wss://alidocs-body.oss-accelerate.aliyuncs.com wss://pre-collab.dingtalk.com;frame-src 'self' h5.m.taobao.com qiye.aliyun.com log.laiwang.com dev.g.alicdn.com g.alicdn.com login.dingtalk.com login2.dingtalk.com *.dingtalk.com mailsso.mxhichina.com wvjbscheme: alipaybridge: alipaymonitor: mmstat.alicdn.com res.mmstat.com ynuf.aliapp.org alidocs.oss-cn-zhangjiakou.aliyuncs.com;font-src 'self' at.alicdn.com dev.g.alicdn.com g.alicdn.com data: *.taobao.net i.alicdn.com;img-src 'self' data: http: fourier.taobao.com *.dingtalk.com *.aliimg.com *.alicdn.com *.mmstat.com ynuf.alipay.com arms-retcode.aliyuncs.com pin.aliyun.com fourier.alibaba.com retcode.taobao.com *.cnzz.com dingtalk-cspase-sh.oss-cn-shanghai.aliyuncs.com dingtalk-cspase-sz.oss-cn-shenzhen.aliyuncs.com restapi.amap.com kcart.alipay.com preview-lippi-space-zjk.oss-cn-zhangjiakou.aliyuncs.com px-intl.ucweb.com px.ucweb.com alidocs.oss-cn-zhangjiakou.aliyuncs.com;media-src 'self' *.dingtalk.com cloud.video.taobao.com videocdn.taobao.com tbm-auth.alicdn.com dev.g.alicdn.com g.alicdn.com;report-uri https://csp.dingtalk.com/csp;","content-type":"application/json","access-control-allow-methods":"POST, GET, OPTIONS, PUT, DELETE","x-acs-trace-id":"97f98d2f26c73a623611f15c466d1969"}}
            System.out.println(JSON.toJSONString(eventWithOptions));
        } catch (Exception _err) {
            _err.printStackTrace();

        }
    }
}
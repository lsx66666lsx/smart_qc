package com.mjoys.smart.core.controller;

import com.mjoys.smart.common.constants.MessageBeanT;
import com.mjoys.smart.common.constants.RocketmqConstant;
import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
import com.mjoys.smart.entity.RuleCheckResult;
import com.mjoys.smart.utils.AsrUtil;
import com.mjoys.smart.utils.DifyUtil;
import jakarta.annotation.Resource;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/dify")
public class DifyController {

    @Resource
    private DifyUtil difyClient;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    @Resource
    private AsrUtil asrUtil;

    @GetMapping("/get")
    public MessageBeanT get() {
        String name = "[{\"callContent\":\"喂（空1.2秒）您好，这里是珠海建行，您在我行有笔定期存款已经到期还未办理转存，我安排网点客户经理给您介绍下最新转存产品信息好吗？!(R130)\",\"callTime\":1739614767097,\"createTime\":\"2025-02-15 18:19:27\",\"flowNodeSeq\":\"R130\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"df831ec0-48dc-11ec-8ea2-2766b20a6b2d\",\"playbackUid\":\"bc68f93446cbd7d428ab52a4edec71bc\",\"robot\":true,\"skipStat\":false,\"tips\":\"开场白\",\"voiceCostTime\":0},{\"analyseType\":6,\"asrResult\":\"你说什么？我没听清。\",\"callContent\":\"你说什么？我没听清。(Q61)\",\"callContentCutPos\":\"你/r,说/v,什么/r,？/w,我/r,没/v,听/v,清/LOC,。/w\",\"callTime\":1739614785964,\"createTime\":\"2025-02-15 18:19:45\",\"flowNodeSeq\":\"Q61\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"qaEntity\":{\"highIntentionQa\":0,\"intentionTag\":\"What\",\"intentionType\":3,\"qaName\":\"227.tmpc_什么事\",\"qaUid\":61,\"qawords\":[{\"scroe\":0.5,\"word\":\"227.tmpc_什么事\"}],\"tagName\":\"227.tmpc_什么事\",\"targetWord\":\"你说#什么#\",\"type\":1},\"robot\":false,\"skipStat\":false,\"tips\":\"中性QA命中\",\"voiceCostTime\":0},{\"callContent\":\"是这样，来电是提醒您在我行有笔定期存款已经到期还未转存，建议您尽快办理转存，以免影响到您的收益。稍后我让客户经理给您具体介绍下转存产品信息及流程好吗？(R104)\",\"callTime\":1739614785964,\"createTime\":\"2025-02-15 18:19:45\",\"flowNodeSeq\":\"R104\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"4997788b06bf0641fdd1d3a729e65e06\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"analyseType\":7,\"asrResult\":\"你再说一遍，我没听清。\",\"callContent\":\"你再说一遍，我没听清。(Y4)\",\"callContentCutPos\":\"你/r,再说/d,一遍/m,，/w,我/r,没/v,听/v,清/LOC,。/w\",\"callTime\":1739614803510,\"createTime\":\"2025-02-15 18:20:03\",\"flowNodeSeq\":\"Y4\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"语态识别命中\",\"toneEntity\":{\"attribute\":6,\"attributeCategoryName\":\"sys.重复\",\"attributeCategoryUid\":4,\"targetWord\":\"Model\",\"tonewords\":[{\"scroe\":0.9999995231628418,\"value\":6,\"word\":\"sys.重复\"}]},\"voiceCostTime\":0},{\"callContent\":\"是这样，来电是提醒您在我行有笔定期存款已经到期还未转存，建议您尽快办理转存，以免影响到您的收益。稍后我让客户经理给您具体介绍下转存产品信息及流程好吗？(R104)\",\"callTime\":1739614803510,\"createTime\":\"2025-02-15 18:20:03\",\"flowNodeSeq\":\"R104\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"4997788b06bf0641fdd1d3a729e65e06\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"analyseType\":1,\"callContent\":\"被叫挂断(UE)\",\"callTime\":1739614814465,\"createTime\":\"2025-02-15 18:20:14\",\"flowNodeSeq\":\"UE\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"被叫挂断\",\"voiceCostTime\":0,\"voiceText\":\"被叫挂断\"}]";
        List<RuleCheckResult> user = difyClient.dialogAgent(name,"app-NisfmIxJbePpEnu7NrEAcJMp");
        return MessageBeanT.success(user);
    }

    @GetMapping("/TestAiDialDataAdditionalTopic")
    public MessageBeanT TestAiDialDataAdditionalTopic() {
//        rocketMQTemplate.send(RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TEST_TOPIC,
//                MessageBuilder
//                        .withPayload()
//                        .build()
//        );
        return MessageBeanT.success();
    }

    @GetMapping("/get1")
    public MessageBeanT get1() {
        String name = "    机器人\n" +
                "    喂（停顿1.5s）您好，我是中国银行河南省分行智能客服，您可参与我行“支付1元即可领取最高18元支付宝立减金”活动，我跟您说一下怎么参加吧？(R1224)\n" +
                "    客户:2025-09-05 09:55:12\n" +
                "    HELLO酷狗。(Q7)\n" +
                "    机器人\n" +
                "    是这样，来电就是提醒您，您现在登录中国银行APP-【生活频道】-【为您优选】-【立减金】-【河南活动入口】，进入活动页面，支付一元可随机领取支付宝立减金3-18元，要不我稍后给您发送一条短信，您也可通过短信链接领取，好吗？(R1255)\n" +
                "    客户:2025-09-05 09:55:18\n" +
                "    ARE YOU(Q65)\n" +
                "    机器人\n" +
                "    我这边是中国银行河南分行(R1181)\n" +
                "    客户:2025-09-05 09:55:27\n" +
                "    THANK YOU我YOU(I)\n" +
                "    机器人\n" +
                "    打断了哦(R1292)\n" +
                "    客户:2025-09-05 09:55:38\n" +
                "    他们别人(Q69)\n" +
                "    机器人\n" +
                "    只要是我行特邀客户都是可以参加本次活动的，您赶紧参加下吧(R1158)\n" +
                "    客户:2025-09-05 09:55:43\n" +
                "    THANK YOU(I)\n" +
                "    机器人\n" +
                "    打断了哦(R1292)\n" +
                "    客户:2025-09-05 09:55:47\n" +
                "    被叫挂断(UE)";
        List<RuleCheckResult> user = difyClient.dialogAgent(name,"app-NisfmIxJbePpEnu7NrEAcJMp");
        return MessageBeanT.success(user);
    }

    @GetMapping("/get2")
    public MessageBeanT get2() {
        String name = "[{\"callContent\":\"喂（停顿1.5s）您好，我是中国银行河南省分行智能客服，您可参与我行“支付1元即可领取最高18元支付宝立减金”活动，我跟您说一下怎么参加吧？(R1224)\",\"callTime\":1757037292335,\"createTime\":\"2025-09-05 09:54:52\",\"flowNodeSeq\":\"R1224\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"00b6f310-3b59-11eb-8fa0-851ff2433fe4\",\"playbackUid\":\"6aa3f74acd324671a256a5785e459957\",\"robot\":true,\"skipStat\":false,\"tips\":\"开场白\",\"voiceCostTime\":0},{\"analyseType\":6,\"asrResult\":\"HELLO酷狗。\",\"callContent\":\"HELLO酷狗。(Q7)\",\"callTime\":1757037312956,\"createTime\":\"2025-09-05 09:55:12\",\"flowNodeSeq\":\"Q7\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"qaEntity\":{\"highIntentionQa\":0,\"intentionTag\":\"What\",\"intentionType\":3,\"qaName\":\"471.com_什么事\",\"qaUid\":7,\"qawords\":[{\"scroe\":1.0,\"word\":\"471.com_什么事\"}],\"tagName\":\"471.com_什么事\",\"targetWord\":\"Model\",\"type\":1},\"robot\":false,\"skipStat\":false,\"tips\":\"中性QA命中\",\"voiceCostTime\":0},{\"callContent\":\"是这样，来电就是提醒您，您现在登录中国银行APP-【生活频道】-【为您优选】-【立减金】-【河南活动入口】，进入活动页面，支付一元可随机领取支付宝立减金3-18元，要不我稍后给您发送一条短信，您也可通过短信链接领取，好吗？(R1255)\",\"callTime\":1757037312956,\"createTime\":\"2025-09-05 09:55:12\",\"flowNodeSeq\":\"R1255\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"a70ca9b600559163d56118e5a00fcf13\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"analyseType\":6,\"asrResult\":\"ARE YOU\",\"callContent\":\"ARE YOU(Q65)\",\"callTime\":1757037318542,\"createTime\":\"2025-09-05 09:55:18\",\"flowNodeSeq\":\"Q65\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"qaEntity\":{\"highIntentionQa\":0,\"intentionTag\":\"Who-你是谁\",\"intentionType\":3,\"qaName\":\"471.com_什么银行\",\"qaUid\":65,\"qawords\":[{\"scroe\":1.0,\"word\":\"471.com_什么银行\"}],\"tagName\":\"471.com_什么银行\",\"targetWord\":\"Model\",\"type\":1},\"robot\":false,\"skipStat\":false,\"tips\":\"中性QA命中\",\"voiceCostTime\":0},{\"callContent\":\"我这边是中国银行河南分行(R1181)\",\"callTime\":1757037318542,\"createTime\":\"2025-09-05 09:55:18\",\"flowNodeSeq\":\"R1181\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"c0209f1837d07e8f25bb270e9a95976a\",\"robot\":true,\"skipStat\":false,\"tips\":\"打断\",\"voiceCostTime\":0},{\"asrResult\":\"THANK YOU我YOU\",\"callContent\":\"THANK YOU我YOU(I)\",\"callTime\":1757037327515,\"createTime\":\"2025-09-05 09:55:27\",\"flowNodeSeq\":\"I\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"voiceCostTime\":0},{\"callContent\":\"打断了哦(R1292)\",\"callTime\":1757037327515,\"createTime\":\"2025-09-05 09:55:27\",\"flowNodeSeq\":\"R1292\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"aa4aa3949579f1fd94f816aa8a12084b\",\"robot\":true,\"skipStat\":false,\"tips\":\"打断\",\"voiceCostTime\":0},{\"analyseType\":6,\"asrResult\":\"他们别人\",\"callContent\":\"他们别人(Q69)\",\"callTime\":1757037338201,\"createTime\":\"2025-09-05 09:55:38\",\"flowNodeSeq\":\"Q69\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"qaEntity\":{\"highIntentionQa\":0,\"intentionTag\":\"要求\",\"intentionType\":1,\"qaName\":\"471.tmpc_其他人能否办理\",\"qaUid\":69,\"qawords\":[{\"scroe\":1.0,\"word\":\"471.tmpc_其他人能否办理\"}],\"tagName\":\"471.tmpc_其他人能否办理\",\"targetWord\":\"Model\",\"type\":1},\"robot\":false,\"skipStat\":false,\"tips\":\"正向QA命中\",\"voiceCostTime\":0},{\"callContent\":\"只要是我行特邀客户都是可以参加本次活动的，您赶紧参加下吧(R1158)\",\"callTime\":1757037338201,\"createTime\":\"2025-09-05 09:55:38\",\"flowNodeSeq\":\"R1158\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"52e921714239aae241bff4be1443765b\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"asrResult\":\"THANK YOU\",\"callContent\":\"THANK YOU(I)\",\"callTime\":1757037343791,\"createTime\":\"2025-09-05 09:55:43\",\"flowNodeSeq\":\"I\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"voiceCostTime\":0},{\"callContent\":\"打断了哦(R1292)\",\"callTime\":1757037343792,\"createTime\":\"2025-09-05 09:55:43\",\"flowNodeSeq\":\"R1292\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"aa4aa3949579f1fd94f816aa8a12084b\",\"robot\":true,\"skipStat\":false,\"tips\":\"打断\",\"voiceCostTime\":0},{\"analyseType\":1,\"callContent\":\"被叫挂断(UE)\",\"callTime\":1757037347474,\"createTime\":\"2025-09-05 09:55:47\",\"flowNodeSeq\":\"UE\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"被叫挂断\",\"voiceCostTime\":0,\"voiceText\":\"被叫挂断\"}]";
        List<RuleCheckResult> user = difyClient.dialogAgent(name,"app-NisfmIxJbePpEnu7NrEAcJMp");
        return MessageBeanT.success(user);
    }

    @GetMapping("/get3")
    public MessageBeanT get3() {
        String name = "机器人\n" +
                "喂（停顿1.5s）您好，我是中国银行河南省分行智能客服，您可参与我行“支付1元即可领取最高18元支付宝立减金”活动，我跟您说一下怎么参加吧？(R1224)\n" +
                "\n" +
                "客户:2025-09-05 09:54:40\n" +
                "嗯，那我你好不客服坚持不住支持法律所啊，稍等一下一个章鱼。(Q8)\n" +
                "\n" +
                "机器人\n" +
                "不好意思，稍微等一下哦，是这样来电就是提醒您，您打断喽，不好意思，稍微等一下哦，主要是我行特邀客户（注：原文“打字喽”推测为口误，修正为“可参与哦”）？(R1256)\n" +
                "\n" +
                "客户:2025-09-05 09:54:50\n" +
                "hello，酷狗，how are you？dowho are youwhere are you有点轻松？(Q7)\n" +
                "\n" +
                "客户:2025-09-05 09:55:00\n" +
                "他们毕业哪一个？(Q69)\n" +
                "\n" +
                "客户:2025-09-05 09:55:10\n" +
                "他总在who are you？(I)";
        List<RuleCheckResult> user = difyClient.dialogAgent(name,"app-NisfmIxJbePpEnu7NrEAcJMp");
        return MessageBeanT.success(user);
    }
    @GetMapping("/getAsr")
    public MessageBeanT get3(@RequestParam("path") String path) {
        String s ="";
        try {
            s=asrUtil.callAnalysisService(path);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return MessageBeanT.success(s);
    }

    @GetMapping("/get4")
    public MessageBeanT get4() {
        String name = "{\"accountId\":302,\"data\":[{\"bankManager\":\"d1914zx12\",\"bankOrg\":\"4478764\",\"bankOrgName\":\"d1914一级机构\",\"batchDetailId\":\"27302518\",\"batchId\":\"91055\",\"batchName\":\"20230802QYQRFVXE-4478764-20250917-d1914一级机构\",\"blacklist\":false,\"callType\":1,\"caller\":\"057100205\",\"dataSourceType\":3,\"dialDuration\":0,\"dialId\":1347927,\"dialStatus\":105,\"dialStatusDesc\":\"占线/拒接\",\"dialTime\":\"2025-09-18 19:41:58\",\"execLogs\":[{\"content\":\"主叫挂断(RE)\",\"robot\":true,\"time\":\"2025-09-18 19:42:35\"}],\"extraInfo\":{\"利率\":\"1001\",\"是否推送企业微信\":\"2\",\"主推产品\":\"3\",\"是否推送好友用\":\"1\",\"网点名称\":\"d1914一级机构\",\"客户名称\":\"gw\",\"客户经理联系方式\":\"13186603608x\",\"网点编号\":\"4478764\",\"归属经理姓名\":\"22\"},\"intentionClassify\":\"5\",\"intentionClassifyDesc\":\"未接通\",\"phone\":\"13186603608\",\"ringDuration\":0,\"robotId\":17,\"roundCount\":0,\"sceneId\":10,\"sceneLabels\":[\"abc\",\"存款\",\"转存\",\"www\"],\"sceneName\":\"d1914Test4\",\"sceneNum\":\"20230802QYQRFVXE\",\"seatConversingDuration\":0,\"taskCompleteStatus\":1,\"taskDetailId\":\"1001\",\"taskId\":\"20230802QYQRFVXE-4478764-20250917\",\"taskName\":\"20230802QYQRFVXE-4478764-20250917-d1914一级机构\"}],\"logId\":\"35544be6-feb5-4407-bea9-5899b698e070\"}";
        rocketMQTemplate.send(RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TOPIC, MessageBuilder
                .withPayload(name)
                .build());
        return MessageBeanT.success();
    }

    @GetMapping("/get5")
    public MessageBeanT get5() {
        String name = "[{\"callContent\":\"喂(空1.2S)您好，我这边是中国银行河南分行，现在您可申请一笔最高50万的分期额度，年化利率低至3.45%，给您介绍下好吗？(R1262)\",\"callTime\":1757037694998,\"createTime\":\"2025-09-05 10:01:34\",\"flowNodeSeq\":\"R1262\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"7029da40-14d6-11eb-9208-2fe10420fca3\",\"playbackUid\":\"11869409cbe8aa6e4079478a42b98ff4\",\"robot\":true,\"skipStat\":false,\"tips\":\"开场白\",\"voiceCostTime\":0},{\"analyseType\":7,\"asrResult\":\"好的\",\"callContent\":\"好的(Y3)\",\"callTime\":1757037710219,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"Y3\",\"hangup\":false,\"main\":true,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"语态识别命中\",\"toneEntity\":{\"attribute\":2,\"attributeCategoryName\":\"8.sys_肯定\",\"attributeCategoryUid\":3,\"matchDictWord\":\"肯定\",\"targetWord\":\"^好的$\",\"tonewords\":[{\"scroe\":1.0,\"value\":2,\"word\":\"8.sys_肯定\"}]},\"voiceCostTime\":0},{\"callContent\":\"给您推荐的是我行明星产品“中银E分期”，纯信用无抵押，可用于日常大额消费，也可以买车，授信额度最高50万元，分期期限最长5年，一万元一个月分期利息仅需15元，稍后我让专属客户经理给您回电详细介绍好吗？(R1261)\",\"callTime\":1757037710219,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"R1261\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"fa1d67d0-0e91-11eb-97a2-c11eaa87dd6b\",\"playbackUid\":\"e1a5048a972df027c4b9fc8874a9e15c\",\"robot\":true,\"skipStat\":false,\"speechText\":\"给您推荐的是我行明星产品“中银E分期”，纯信用无抵押，可用于日常大额消费，也可以买车，授信额度最高50万元，分期期限最长5年，一万元一个月分期利息仅需15元，稍后我让专属客户经理给您回电详细介绍好吗？\",\"voiceCostTime\":0},{\"analyseType\":1,\"callContent\":\"被叫挂断(UE)\",\"callTime\":1757037710885,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"UE\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"被叫挂断\",\"voiceCostTime\":0,\"voiceText\":\"被叫挂断\"}]";
        AiSmartDialQcMsg aiSmartDialQcMsg = new AiSmartDialQcMsg();
        HashMap<Integer, Long> map = new HashMap<>();
        map.put(27, 9005L);
        aiSmartDialQcMsg.setMap(map);
        aiSmartDialQcMsg.setDialId(1346107);
        aiSmartDialQcMsg.setContent(name);
        rocketMQTemplate.send(RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC, MessageBuilder
                .withPayload(aiSmartDialQcMsg)
                .build());
        return MessageBeanT.success();
    }


}
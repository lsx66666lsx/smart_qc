//package com.mjoys.smart.core.controller;
//
//import com.alibaba.fastjson2.JSON;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mjoys.smart.common.constants.MessageBeanT;
//import com.mjoys.smart.common.constants.RocketmqConstant;
//import com.mjoys.smart.core.config.NumberGeneratorUtil;
//import com.mjoys.smart.core.dto.Msg.AiSmartDialQcMsg;
//import com.mjoys.smart.entity.AsrAnalyResult;
//import com.mjoys.smart.entity.asr.CallRecord;
//import com.mjoys.smart.entity.RuleCheckResultVo;
//import com.mjoys.smart.utils.AsrUtil;
//import com.mjoys.smart.utils.DifyUtil;
//import jakarta.annotation.Resource;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.http.*;
//import org.springframework.pulsar.core.PulsarTemplate;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/dify")
//public class DifyController {
//
//    @Resource
//    private DifyUtil difyClient;
//    @Resource
//    private PulsarTemplate<String> pulsarTemplate;
//
//    @Resource
//    private AsrUtil asrUtil;
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Resource
//    private RestTemplate restTemplate;
//
//    @Value("${asr.addr}")
//    private String addr;
//
//    @GetMapping("/get")
//    public MessageBeanT get() {
//        String name = "[{\"callContent\":\"喂（空1.2秒）您好，这里是珠海建行，您在我行有笔定期存款已经到期还未办理转存，我安排网点客户经理给您介绍下最新转存产品信息好吗？!(R130)\",\"callTime\":1739614767097,\"createTime\":\"2025-02-15 18:19:27\",\"flowNodeSeq\":\"R130\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"df831ec0-48dc-11ec-8ea2-2766b20a6b2d\",\"playbackUid\":\"bc68f93446cbd7d428ab52a4edec71bc\",\"robot\":true,\"skipStat\":false,\"tips\":\"开场白\",\"voiceCostTime\":0},{\"analyseType\":6,\"asrResult\":\"你说什么？我没听清。\",\"callContent\":\"你说什么？我没听清。(Q61)\",\"callContentCutPos\":\"你/r,说/v,什么/r,？/w,我/r,没/v,听/v,清/LOC,。/w\",\"callTime\":1739614785964,\"createTime\":\"2025-02-15 18:19:45\",\"flowNodeSeq\":\"Q61\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"qaEntity\":{\"highIntentionQa\":0,\"intentionTag\":\"What\",\"intentionType\":3,\"qaName\":\"227.tmpc_什么事\",\"qaUid\":61,\"qawords\":[{\"scroe\":0.5,\"word\":\"227.tmpc_什么事\"}],\"tagName\":\"227.tmpc_什么事\",\"targetWord\":\"你说#什么#\",\"type\":1},\"robot\":false,\"skipStat\":false,\"tips\":\"中性QA命中\",\"voiceCostTime\":0},{\"callContent\":\"是这样，来电是提醒您在我行有笔定期存款已经到期还未转存，建议您尽快办理转存，以免影响到您的收益。稍后我让客户经理给您具体介绍下转存产品信息及流程好吗？(R104)\",\"callTime\":1739614785964,\"createTime\":\"2025-02-15 18:19:45\",\"flowNodeSeq\":\"R104\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"4997788b06bf0641fdd1d3a729e65e06\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"analyseType\":7,\"asrResult\":\"你再说一遍，我没听清。\",\"callContent\":\"你再说一遍，我没听清。(Y4)\",\"callContentCutPos\":\"你/r,再说/d,一遍/m,，/w,我/r,没/v,听/v,清/LOC,。/w\",\"callTime\":1739614803510,\"createTime\":\"2025-02-15 18:20:03\",\"flowNodeSeq\":\"Y4\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"语态识别命中\",\"toneEntity\":{\"attribute\":6,\"attributeCategoryName\":\"sys.重复\",\"attributeCategoryUid\":4,\"targetWord\":\"Model\",\"tonewords\":[{\"scroe\":0.9999995231628418,\"value\":6,\"word\":\"sys.重复\"}]},\"voiceCostTime\":0},{\"callContent\":\"是这样，来电是提醒您在我行有笔定期存款已经到期还未转存，建议您尽快办理转存，以免影响到您的收益。稍后我让客户经理给您具体介绍下转存产品信息及流程好吗？(R104)\",\"callTime\":1739614803510,\"createTime\":\"2025-02-15 18:20:03\",\"flowNodeSeq\":\"R104\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"playbackUid\":\"4997788b06bf0641fdd1d3a729e65e06\",\"robot\":true,\"skipStat\":false,\"voiceCostTime\":0},{\"analyseType\":1,\"callContent\":\"被叫挂断(UE)\",\"callTime\":1739614814465,\"createTime\":\"2025-02-15 18:20:14\",\"flowNodeSeq\":\"UE\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"被叫挂断\",\"voiceCostTime\":0,\"voiceText\":\"被叫挂断\"}]";
//        RuleCheckResultVo user = difyClient.dialogAgent(name, "app-Czjt0cWZyZiScBpxpscN54PI");
//        return MessageBeanT.success(user);
//    }
//
//    /**
//     * 测试AI外呼数据追加
//     * @return
//     */
//    @GetMapping("/TestAiDialDataAdditionalTopic")
//    public MessageBeanT TestAiDialDataAdditionalTopic() {
////        rocketMQTemplate.send(RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TEST_TOPIC,
////                MessageBuilder
////                        .withPayload()
////                        .build()
////        );
//        return MessageBeanT.success();
//    }
//
//
//    @GetMapping("/get4")
//    public MessageBeanT get4() {
//        String name = "{\"accountId\":280,\"data\":[{\"bankManager\":\"hzy111\",\"bankOrg\":\"17\",\"bankOrgName\":\"河南中行\",\"batchDetailId\":\"28598212\",\"batchId\":\"106926\",\"batchName\":\"test22222-河南中行\",\"blacklist\":false,\"callRecordPath\":\"/sound/20251022/60/057100206018630035860-73076b9c7fe4446f9acb9a4144e15fc6-1761115655838.oga\",\"callType\":2,\"caller\":\"057100206\",\"dataSourceType\":1,\"dialDuration\":32,\"dialId\":2166461,\"dialStatus\":1,\"dialStatusDesc\":\"已接通\",\"dialTime\":\"2025-10-22 14:47:33\",\"execLogs\":[{\"content\":\"您好，我这边是中国银行河南分行，现在您可申请一笔最高50万的分期额度，年化利率低至3.45%，给您介绍下好吗？\",\"flowNode\":{\"needHangup\":false,\"nodeId\":\"7029da40-14d6-11eb-9208-2fe10420fca3\"},\"robot\":true,\"time\":\"2025-10-22 14:47:47\"},{\"content\":\"讲人工。\",\"robot\":false,\"time\":\"2025-10-22 14:48:00\"},{\"content\":\"不好意思我没听清，您刚说了什么\",\"robot\":true,\"time\":\"2025-10-22 14:48:00\"},{\"content\":\"转人工。\",\"qaEntity\":{\"qaName\":\"2322.转人工\"},\"robot\":false,\"time\":\"2025-10-22 14:48:07\"},{\"content\":\"好的，马上转\",\"robot\":true,\"time\":\"2025-10-22 14:48:07\"},{\"content\":\"主叫挂断\",\"robot\":true,\"time\":\"2025-10-22 14:48:19\"}],\"extraInfo\":{\"客户名称\":\"zzz\",\"性别\":\"男\"},\"followUserId\":63580,\"hangupTime\":\"2025-10-22 14:48:19\",\"intentionClassify\":\"508564b6-0e24-4945-919a-0949d5101245\",\"intentionClassifyDesc\":\"无意向\",\"phone\":\"18630035860\",\"pickupTime\":\"2025-10-22 14:47:47\",\"ringDuration\":14,\"robotId\":2322,\"roundCount\":2,\"sceneId\":232,\"sceneLabels\":[\"快贷\"],\"sceneName\":\"中银E分期-河南中行（日常利率版）-ajy测试\",\"sceneNum\":\"20250905PKDEWYAD\",\"seatConversingDuration\":7,\"tag\":\"开场白听完,转人工(QA:转人工),2322.转人工,转接成功\",\"taskCompleteStatus\":1,\"taskDetailId\":\"20251022143043VXLZ-clpwbmpd\",\"taskId\":\"20251022143043VXLZ\",\"taskName\":\"test22222-河南中行\",\"transferResult\":3}],\"logId\":\"2e804c53-7bee-4603-8490-ba8217d85ece\"}";
//        pulsarTemplate.send(RocketmqConstant.AI_DIAL_DATA_ADDITIONAL_TOPIC, name);
//        return MessageBeanT.success();
//    }
//
//    @GetMapping("/get5")
//    public MessageBeanT get5() {
//        String name = "[{\"callContent\":\"喂(空1.2S)您好，我这边是中国银行河南分行，现在您可申请一笔最高50万的分期额度，年化利率低至3.45%，给您介绍下好吗？(R1262)\",\"callTime\":1757037694998,\"createTime\":\"2025-09-05 10:01:34\",\"flowNodeSeq\":\"R1262\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"7029da40-14d6-11eb-9208-2fe10420fca3\",\"playbackUid\":\"11869409cbe8aa6e4079478a42b98ff4\",\"robot\":true,\"skipStat\":false,\"tips\":\"开场白\",\"voiceCostTime\":0},{\"analyseType\":7,\"asrResult\":\"好的\",\"callContent\":\"好的(Y3)\",\"callTime\":1757037710219,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"Y3\",\"hangup\":false,\"main\":true,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"语态识别命中\",\"toneEntity\":{\"attribute\":2,\"attributeCategoryName\":\"8.sys_肯定\",\"attributeCategoryUid\":3,\"matchDictWord\":\"肯定\",\"targetWord\":\"^好的$\",\"tonewords\":[{\"scroe\":1.0,\"value\":2,\"word\":\"8.sys_肯定\"}]},\"voiceCostTime\":0},{\"callContent\":\"给您推荐的是我行明星产品“中银E分期”，纯信用无抵押，可用于日常大额消费，也可以买车，授信额度最高50万元，分期期限最长5年，一万元一个月分期利息仅需15元，稍后我让专属客户经理给您回电详细介绍好吗？(R1261)\",\"callTime\":1757037710219,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"R1261\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"nodeId\":\"fa1d67d0-0e91-11eb-97a2-c11eaa87dd6b\",\"playbackUid\":\"e1a5048a972df027c4b9fc8874a9e15c\",\"robot\":true,\"skipStat\":false,\"speechText\":\"给您推荐的是我行明星产品“中银E分期”，纯信用无抵押，可用于日常大额消费，也可以买车，授信额度最高50万元，分期期限最长5年，一万元一个月分期利息仅需15元，稍后我让专属客户经理给您回电详细介绍好吗？\",\"voiceCostTime\":0},{\"analyseType\":1,\"callContent\":\"被叫挂断(UE)\",\"callTime\":1757037710885,\"createTime\":\"2025-09-05 10:01:50\",\"flowNodeSeq\":\"UE\",\"hangup\":false,\"main\":false,\"matchCostTime\":0,\"needStudy\":false,\"robot\":false,\"skipStat\":false,\"tips\":\"被叫挂断\",\"voiceCostTime\":0,\"voiceText\":\"被叫挂断\"}]";
//        AiSmartDialQcMsg aiSmartDialQcMsg = new AiSmartDialQcMsg();
//        HashMap<Integer, Long> map = new HashMap<>();
//        map.put(27, 9005L);
//        aiSmartDialQcMsg.setMap(map);
//        aiSmartDialQcMsg.setDialId(1346107);
//        aiSmartDialQcMsg.setContent(name);
//        pulsarTemplate.send(RocketmqConstant.DIAL_QUALITY_CHECK_TOPIC,JSON.toJSONString(aiSmartDialQcMsg));
//        return MessageBeanT.success();
//    }
//
//    @Resource
//    private NumberGeneratorUtil numberGeneratorUtil;
//    @GetMapping("/get6")
//    public MessageBeanT get6() {
//        String s = numberGeneratorUtil.generateSingle("GT", "task");
//        System.out.println( s);
//        List<Integer> objects = new ArrayList<>();
//        System.out.println(objects.size());
//        return MessageBeanT.success();
//    }
//
//
//    /**
//     * 对录音文本对两个列表分别排序，在进行组装
//     * @return
//     * @throws JsonProcessingException
//     */
//    @GetMapping("/get8")
//    public MessageBeanT get8() throws JsonProcessingException {
//        String s="{\"is_final\":false,\"mode\":\"offline\",\"stamp_sents\":[{\"end\":12215,\"punc\":\"，\",\"start\":6900,\"text_seg\":\"嗯 嗯\",\"ts_list\":[[6900,7385],[11860,12215]]},{\"end\":26645,\"punc\":\"，\",\"start\":14500,\"text_seg\":\"谁 你 从 哪 知 道 我 的 手 机 号 的\",\"ts_list\":[[14500,14785],[25120,25380],[25380,25540],[25540,25660],[25660,25760],[25760,25880],[25880,25980],[25980,26080],[26080,26160],[26160,26260],[26260,26440],[26440,26645]]},{\"end\":39190,\"punc\":\"，\",\"start\":38620,\"text_seg\":\"你 介 绍 一 下\",\"ts_list\":[[38620,38700],[38700,38780],[38780,38940],[38940,39040],[39040,39190]]},{\"end\":48129,\"punc\":\"，\",\"start\":47750,\"text_seg\":\"可 以 的\",\"ts_list\":[[47750,47910],[47910,48010],[48010,48129]]},{\"end\":48985,\"punc\":\"，\",\"start\":48129,\"text_seg\":\"你 介 绍 一 下 吧\",\"ts_list\":[[48129,48270],[48270,48350],[48350,48530],[48530,48629],[48629,48750],[48750,48985]]},{\"end\":71105,\"punc\":\"，\",\"start\":70190,\"text_seg\":\"透 明 就 可 以 了\",\"ts_list\":[[70190,70310],[70310,70490],[70490,70610],[70610,70770],[70770,70870],[70870,71105]]},{\"end\":79925,\"punc\":\"？\",\"start\":78260,\"text_seg\":\"我 说 报 名 就 可 以 抽 奖 吗\",\"ts_list\":[[78260,78400],[78400,78600],[78600,78740],[78740,78920],[78920,79040],[79040,79140],[79140,79280],[79280,79420],[79420,79660],[79660,79925]]},{\"end\":93335,\"punc\":\"，\",\"start\":91869,\"text_seg\":\"一 万 元 可 以 过 一 次 了\",\"ts_list\":[[91869,91990],[91990,92150],[92150,92409],[92409,92510],[92510,92610],[92610,92810],[92810,92890],[92890,93130],[93130,93335]]},{\"end\":110924,\"punc\":\"？\",\"start\":108270,\"text_seg\":\"那 我 存 两 万 能 抽 两 次 吗\",\"ts_list\":[[108270,108469],[108469,108909],[108909,109170],[109170,109409],[109409,109729],[109729,109990],[109990,110210],[110210,110390],[110390,110630],[110630,110924]]},{\"end\":118255,\"punc\":\"，\",\"start\":116950,\"text_seg\":\"最 高 一 百 八 十 八 是 吧\",\"ts_list\":[[116950,117149],[117149,117250],[117250,117369],[117369,117490],[117490,117590],[117590,117710],[117710,117869],[117869,117990],[117990,118255]]},{\"end\":132645,\"punc\":\"，\",\"start\":130810,\"text_seg\":\"所 以 就 百 分 百 能 够 做 的\",\"ts_list\":[[130810,130910],[130910,131030],[131030,131230],[131230,131370],[131370,131530],[131530,131910],[131910,132010],[132010,132190],[132190,132350],[132350,132645]]},{\"end\":148305,\"punc\":\"，\",\"start\":147670,\"text_seg\":\"怎 么 参 加\",\"ts_list\":[[147670,147810],[147810,147890],[147890,148010],[148010,148305]]},{\"end\":153254,\"punc\":\"？\",\"start\":152379,\"text_seg\":\"怎 么 参 加 呀\",\"ts_list\":[[152379,152519],[152519,152659],[152659,152799],[152799,152959],[152959,153254]]},{\"end\":174334,\"punc\":\"，\",\"start\":170220,\"text_seg\":\"好 的 好 的\",\"ts_list\":[[170220,170360],[170360,170595],[173810,174030],[174030,174334]]},{\"end\":176785,\"punc\":\"，\",\"start\":176510,\"text_seg\":\"嗯\",\"ts_list\":[[176510,176785]]},{\"end\":184025,\"punc\":\"，\",\"start\":183700,\"text_seg\":\"喂\",\"ts_list\":[[183700,184025]]},{\"end\":186375,\"punc\":\"。\",\"start\":185780,\"text_seg\":\"他 换 了 他\",\"ts_list\":[[185780,185920],[185920,186060],[186060,186180],[186180,186375]]}],\"stamp_sents_channel_two\":[{\"end\":7385,\"punc\":\"，\",\"start\":6900,\"text_seg\":\"喂\",\"ts_list\":[[6900,7385]]},{\"end\":14785,\"punc\":\"，\",\"start\":11860,\"text_seg\":\"你 好\",\"ts_list\":[[11860,12215],[14500,14785]]},{\"end\":39040,\"punc\":\"，\",\"start\":25120,\"text_seg\":\"我 是 中 行 江 苏 分 行 这 的 客 服 代 表 呃\",\"ts_list\":[[25120,25380],[25380,25540],[25540,25660],[25660,25760],[25760,25880],[25880,25980],[25980,26080],[26080,26160],[26160,26260],[26260,26440],[26440,26645],[38620,38700],[38700,38780],[38780,38940],[38940,39040]]},{\"end\":48985,\"punc\":\"，\",\"start\":39040,\"text_seg\":\"现 在 有 个 专 属 福 利 活 动\",\"ts_list\":[[39040,39190],[47750,47910],[47910,48010],[48010,48129],[48129,48270],[48270,48350],[48350,48530],[48530,48629],[48629,48750],[48750,48985]]},{\"end\":78400,\"punc\":\"。\",\"start\":70190,\"text_seg\":\"想 邀 请 您 参 加 呢\",\"ts_list\":[[70190,70310],[70310,70490],[70490,70610],[70610,70770],[70770,70870],[70870,71105],[78260,78400]]},{\"end\":78600,\"punc\":\"，\",\"start\":78400,\"text_seg\":\"哎\",\"ts_list\":[[78400,78600]]},{\"end\":92150,\"punc\":\"？\",\"start\":78600,\"text_seg\":\"我 给 您 介 绍 一 下 可 以 吗\",\"ts_list\":[[78600,78740],[78740,78920],[78920,79040],[79040,79140],[79140,79280],[79280,79420],[79420,79660],[79660,79925],[91869,91990],[91990,92150]]},{\"end\":92409,\"punc\":\"，\",\"start\":92150,\"text_seg\":\"呃\",\"ts_list\":[[92150,92409]]},{\"end\":93130,\"punc\":\"，\",\"start\":92409,\"text_seg\":\"您 是 我 行 的\",\"ts_list\":[[92409,92510],[92510,92610],[92610,92810],[92810,92890],[92890,93130]]},{\"end\":108909,\"punc\":\"，\",\"start\":93130,\"text_seg\":\"待 发 信\",\"ts_list\":[[93130,93335],[108270,108469],[108469,108909]]},{\"end\":117369,\"punc\":\"。\",\"start\":108909,\"text_seg\":\"客 户 有 预 留 过 联 系 方 式 的\",\"ts_list\":[[108909,109170],[109170,109409],[109409,109729],[109729,109990],[109990,110210],[110210,110390],[110390,110630],[110630,110924],[116950,117149],[117149,117250],[117250,117369]]},{\"end\":117490,\"punc\":\"，\",\"start\":117369,\"text_seg\":\"呃\",\"ts_list\":[[117369,117490]]},{\"end\":132190,\"punc\":\"，\",\"start\":117490,\"text_seg\":\"像 本 次 电 话 呢 是 系 统 自 动 呼 出\",\"ts_list\":[[117490,117590],[117590,117710],[117710,117869],[117869,117990],[117990,118255],[130810,130910],[130910,131030],[131030,131230],[131230,131370],[131370,131530],[131530,131910],[131910,132010],[132010,132190]]},{\"end\":152799,\"punc\":\"，\",\"start\":132190,\"text_seg\":\"我 是 看 不 到 您 号 码 的\",\"ts_list\":[[132190,132350],[132350,132645],[147670,147810],[147810,147890],[147890,148010],[148010,148305],[152379,152519],[152519,152659],[152659,152799]]},{\"end\":170595,\"punc\":\"。\",\"start\":152799,\"text_seg\":\"您 放 心 哈\",\"ts_list\":[[152799,152959],[152959,153254],[170220,170360],[170360,170595]]},{\"end\":174334,\"punc\":\"，\",\"start\":173810,\"text_seg\":\"你 好\",\"ts_list\":[[173810,174030],[174030,174334]]},{\"end\":186060,\"punc\":\"？\",\"start\":176510,\"text_seg\":\"能 听 到 吗\",\"ts_list\":[[176510,176785],[183700,184025],[185780,185920],[185920,186060]]},{\"end\":186180,\"punc\":\"，\",\"start\":186060,\"text_seg\":\"呃\",\"ts_list\":[[186060,186180]]},{\"end\":18230,\"punc\":\"。\",\"start\":186180,\"text_seg\":\"来 电 是 邀 请 您 参 加 代 发 新 客 户 资 产 提 升 活 动 的\",\"ts_list\":[[186180,186375],[2930,13385],[14650,14770],[14770,15090],[15090,15250],[15250,15510],[15510,15730],[15730,15930],[15930,16090],[16090,16290],[16290,16450],[16450,16690],[16690,16810],[16810,16930],[16930,17030],[17030,17170],[17170,17270],[17270,17790],[17790,18090],[18090,18230]]},{\"end\":18370,\"punc\":\"，\",\"start\":18230,\"text_seg\":\"呃\",\"ts_list\":[[18230,18370]]},{\"end\":20430,\"punc\":\"，\",\"start\":18370,\"text_seg\":\"你 只 要 报 名 活 动 且 资 产 提 升 达 标\",\"ts_list\":[[18370,18530],[18530,18730],[18730,18830],[18830,19010],[19010,19110],[19110,19250],[19250,19410],[19410,19670],[19670,19770],[19770,19890],[19890,20010],[20010,20150],[20150,20250],[20250,20430]]},{\"end\":21670,\"punc\":\"，\",\"start\":20430,\"text_seg\":\"就 可 以 参 与 抽 奖\",\"ts_list\":[[20430,20810],[20810,21030],[21030,21150],[21150,21250],[21250,21350],[21350,21490],[21490,21670]]},{\"end\":31340,\"punc\":\"，\",\"start\":21670,\"text_seg\":\"有 机 会 可 以 抽 取 最 高 一 百 八 十 八 元 的 微 信 预 减 金 呢 数 量 有 限\",\"ts_list\":[[21670,21790],[21790,21910],[21910,22030],[22030,22150],[22150,22535],[27779,28000],[28000,28099],[28099,28300],[28300,28400],[28400,28580],[28580,28720],[28720,28820],[28820,29000],[29000,29140],[29140,29300],[29300,29599],[29599,29740],[29740,29880],[29880,30000],[30000,30140],[30140,30240],[30240,30400],[30400,30539],[30539,30720],[30720,31099],[31099,31340]]},{\"end\":31960,\"punc\":\"。\",\"start\":31340,\"text_seg\":\"先 到 先 得\",\"ts_list\":[[31340,31520],[31520,31680],[31680,31820],[31820,31960]]},{\"end\":32140,\"punc\":\"，\",\"start\":31960,\"text_seg\":\"呃\",\"ts_list\":[[31960,32140]]},{\"end\":34460,\"punc\":\"。\",\"start\":32140,\"text_seg\":\"那 具 体 我 让 客 户 经 理 给 您 介 绍 一 下 吧\",\"ts_list\":[[32140,32259],[32259,32460],[32460,32559],[32559,32759],[32759,32860],[32860,33059],[33059,33160],[33160,33480],[33480,33579],[33579,33700],[33700,33800],[33800,33920],[33920,34040],[34040,34160],[34160,34280],[34280,34460]]},{\"end\":34720,\"punc\":\"，\",\"start\":34460,\"text_seg\":\"啊\",\"ts_list\":[[34460,34720]]},{\"end\":44739,\"punc\":\"，\",\"start\":34720,\"text_seg\":\"不 好 意 思 啊\",\"ts_list\":[[34720,34840],[34840,35000],[35000,35239],[35239,35565],[44620,44739]]},{\"end\":50260,\"punc\":\"，\",\"start\":44739,\"text_seg\":\"我 没 太 听 清 呃\",\"ts_list\":[[44739,44980],[44980,45100],[45100,45200],[45200,45360],[45360,45715],[50000,50260]]},{\"end\":51680,\"punc\":\"？\",\"start\":50260,\"text_seg\":\"您 可 以 再 说 一 下 吗\",\"ts_list\":[[50260,50420],[50420,50660],[50660,50899],[50899,51000],[51000,51120],[51120,51260],[51260,51360],[51360,51680]]},{\"end\":51780,\"punc\":\"，\",\"start\":51680,\"text_seg\":\"啊\",\"ts_list\":[[51680,51780]]},{\"end\":53300,\"punc\":\"，\",\"start\":51780,\"text_seg\":\"就 是 您 报 名 活 动 后\",\"ts_list\":[[51780,51960],[51960,52160],[52160,52320],[52320,52660],[52660,52800],[52800,52940],[52940,53040],[53040,53300]]},{\"end\":57980,\"punc\":\"。\",\"start\":53300,\"text_seg\":\"需 要 您 当 月 的 日 均 金 融 资 产 呢 比 上 个 月 提 升 一 万 元 及 以 上\",\"ts_list\":[[53300,53399],[53399,53579],[53579,54059],[54059,54300],[54300,54480],[54480,54600],[54600,54720],[54720,54820],[54820,55020],[55020,55180],[55180,55500],[55500,55739],[55739,55840],[55840,56040],[56040,56199],[56199,56340],[56340,56440],[56440,56760],[56760,56920],[56920,57040],[57040,57120],[57120,57220],[57220,57320],[57320,57460],[57460,57980]]},{\"end\":60320,\"punc\":\"，\",\"start\":57980,\"text_seg\":\"那 次 月 是 可 以 参 与 我 们 的 抽 奖 的 呃\",\"ts_list\":[[57980,58140],[58140,58300],[58300,58420],[58420,58519],[58519,58660],[58660,58820],[58820,59100],[59100,59239],[59239,59480],[59480,59600],[59600,59739],[59739,59840],[59840,59960],[59960,60140],[60140,60320]]},{\"end\":61760,\"punc\":\"，\",\"start\":60320,\"text_seg\":\"就 是 报 名 活 动 后 呢\",\"ts_list\":[[60320,60460],[60460,60559],[60559,60680],[60680,60800],[60800,60920],[60920,61100],[61100,61620],[61620,61760]]},{\"end\":72680,\"punc\":\"。\",\"start\":61760,\"text_seg\":\"你 主 要 本 月 的 月 日 期 信 用 资 产 比 上 个 月 提 升 满 一 万 元 及 以 上\",\"ts_list\":[[61760,61960],[61960,62040],[62040,62360],[62360,62460],[62460,62600],[62600,62760],[62760,63360],[63360,63600],[63600,63739],[63739,63840],[63840,64019],[64019,64140],[64140,64280],[64280,64379],[64379,64519],[64519,64680],[64680,64820],[64820,64920],[64920,65059],[65059,65159],[65159,65360],[65360,65460],[65460,65580],[65580,65935],[72200,72540],[72540,72680]]},{\"end\":82420,\"punc\":\"。\",\"start\":72680,\"text_seg\":\"那 次 月 即 可 抽 奖 是 可 以 抽 取 三 十 到 一 百 八 十 八 元 的 v c v 险 金\",\"ts_list\":[[72680,72860],[72860,72980],[72980,73060],[73060,73160],[73160,73240],[73240,73340],[73340,73460],[73460,73620],[73620,74100],[74100,74360],[74360,74520],[74520,74620],[74620,74700],[74700,74800],[74800,74980],[74980,75080],[75080,75200],[75200,75585],[80960,81160],[81160,81320],[81320,81440],[81440,81600],[81600,81740],[81740,81880],[81880,81980],[81980,82100],[82100,82420]]},{\"end\":82520,\"punc\":\"，\",\"start\":82420,\"text_seg\":\"呃\",\"ts_list\":[[82420,82520]]},{\"end\":83500,\"punc\":\"，\",\"start\":82520,\"text_seg\":\"在 活 动 期 间\",\"ts_list\":[[82520,82700],[82700,82900],[82900,83040],[83040,83280],[83280,83500]]},{\"end\":86820,\"punc\":\"，\",\"start\":83500,\"text_seg\":\"每 位 客 户 限 参 与 一 次 呃 参 加 本 次 活 动 达 标 哈\",\"ts_list\":[[83500,83640],[83640,83820],[83820,83940],[83940,84080],[84080,84180],[84180,84420],[84420,84600],[84600,84800],[84800,84960],[84960,85060],[85060,85280],[85280,85420],[85420,85700],[85700,85800],[85800,85960],[85960,86140],[86140,86260],[86260,86380],[86380,86820]]},{\"end\":88160,\"punc\":\"，\",\"start\":86820,\"text_seg\":\"有 机 会 抽 取 最 低 三 十 元\",\"ts_list\":[[86820,87060],[87060,87280],[87280,87440],[87440,87580],[87580,87680],[87680,87780],[87780,87920],[87920,88000],[88000,88080],[88080,88160]]},{\"end\":96020,\"punc\":\"，\",\"start\":88160,\"text_seg\":\"最 高 一 百 八 十 八 元 的 微 信 遇 险 金 啊\",\"ts_list\":[[88160,88260],[88260,88340],[88340,88520],[88520,88935],[94280,94480],[94480,94580],[94580,94780],[94780,94880],[94880,95020],[95020,95180],[95180,95300],[95300,95480],[95480,95720],[95720,95920],[95920,96020]]},{\"end\":98180,\"punc\":\"，\",\"start\":96020,\"text_seg\":\"但 是 权 益 数 量 有 限 已 完 即 止\",\"ts_list\":[[96020,96220],[96220,96380],[96380,96620],[96620,96800],[96800,96980],[96980,97080],[97080,97280],[97280,97440],[97440,97540],[97540,97620],[97620,97980],[97980,98180]]},{\"end\":99260,\"punc\":\"。\",\"start\":98180,\"text_seg\":\"还 请 抓 紧 参 加\",\"ts_list\":[[98180,98340],[98340,98520],[98520,98720],[98720,98820],[98820,99060],[99060,99260]]},{\"end\":99360,\"punc\":\"，\",\"start\":99260,\"text_seg\":\"呃\",\"ts_list\":[[99260,99360]]},{\"end\":102060,\"punc\":\"，\",\"start\":99360,\"text_seg\":\"本 次 活 动 奖 品 数 量 是 三 十 万 份\",\"ts_list\":[[99360,99540],[99540,99700],[99700,99840],[99840,99940],[99940,100380],[100380,100600],[100600,100780],[100780,101040],[101040,101140],[101140,101280],[101280,101440],[101440,101880],[101880,102060]]},{\"end\":103480,\"punc\":\"，\",\"start\":102060,\"text_seg\":\"那 就 是 数 量 有 限\",\"ts_list\":[[102060,102160],[102160,102260],[102260,102460],[102460,102740],[102740,102920],[102920,103220],[103220,103480]]},{\"end\":112940,\"punc\":\"。\",\"start\":103480,\"text_seg\":\"发 完 即 止 的 那 越 早 参 加 越 容 易 领 到 权 益 啊\",\"ts_list\":[[103480,103580],[103580,103700],[103700,103820],[103820,103940],[103940,104120],[104120,104300],[104300,104440],[104440,104540],[104540,104660],[104660,104780],[104780,104960],[104960,105345],[111860,112080],[112080,112280],[112280,112440],[112440,112540],[112540,112659],[112659,112940]]},{\"end\":113260,\"punc\":\"，\",\"start\":112940,\"text_seg\":\"你 好\",\"ts_list\":[[112940,113080],[113080,113260]]},{\"end\":114060,\"punc\":\"？\",\"start\":113260,\"text_seg\":\"能 听 到 吗\",\"ts_list\":[[113260,113420],[113420,113680],[113680,113920],[113920,114060]]},{\"end\":114200,\"punc\":\"，\",\"start\":114060,\"text_seg\":\"呃\",\"ts_list\":[[114060,114200]]},{\"end\":123180,\"punc\":\"，\",\"start\":114200,\"text_seg\":\"您 可 以 登 录 中 国 银 行 手 机 银 行 首 页 搜 索 待 发 新 资 产 提 升 呃\",\"ts_list\":[[114200,114300],[114300,114655],[119080,119320],[119320,119420],[119420,119620],[119620,119780],[119780,119920],[119920,120080],[120080,120220],[120220,120320],[120320,120500],[120500,120760],[120760,120920],[120920,121040],[121040,121220],[121220,121380],[121380,121600],[121600,121740],[121740,121960],[121960,122100],[122100,122280],[122280,122700],[122700,122880],[122880,123080],[123080,123180]]},{\"end\":124420,\"punc\":\"，\",\"start\":123180,\"text_seg\":\"在 页 面 报 名 活 动 后 呢\",\"ts_list\":[[123180,123300],[123300,123420],[123420,123600],[123600,123760],[123760,123880],[123880,124080],[124080,124180],[124180,124300],[124300,124420]]},{\"end\":133090,\"punc\":\"。\",\"start\":124420,\"text_seg\":\"当 月 的 日 行 金 融 资 产 比 上 月 提 升 一 万 元 及 以 上 就 算 达 标 了\",\"ts_list\":[[124420,124540],[124540,125060],[125060,125260],[125260,125380],[125380,125580],[125580,125740],[125740,125880],[125880,125960],[125960,126100],[126100,126260],[126260,126520],[126520,126620],[126620,126820],[126820,126980],[126980,127400],[127400,127580],[127580,127780],[127780,127880],[127880,128080],[128080,128240],[128240,128595],[132470,132690],[132690,132790],[132790,132990],[132990,133090]]},{\"end\":133310,\"punc\":\"，\",\"start\":133090,\"text_seg\":\"呃\",\"ts_list\":[[133090,133310]]},{\"end\":136170,\"punc\":\"？\",\"start\":133310,\"text_seg\":\"那 具 体 我 转 接 客 户 经 理 和 您 说 好 吗\",\"ts_list\":[[133310,133450],[133450,133710],[133710,133870],[133870,134050],[134050,134310],[134310,134450],[134450,134630],[134630,134750],[134750,135290],[135290,135470],[135470,135590],[135590,135790],[135790,135890],[135890,136010],[136010,136170]]},{\"end\":136590,\"punc\":\"，\",\"start\":136170,\"text_seg\":\"好 的\",\"ts_list\":[[136170,136450],[136450,136590]]},{\"end\":137790,\"punc\":\"，\",\"start\":136590,\"text_seg\":\"现 在 为 您 转 接\",\"ts_list\":[[136590,136730],[136730,136890],[136890,137070],[137070,137430],[137430,137690],[137690,137790]]},{\"end\":138910,\"punc\":\"。\",\"start\":137790,\"text_seg\":\"请 不 要 挂 机 喂 喂\",\"ts_list\":[[137790,137930],[137930,138070],[138070,138310],[138310,138490],[138490,138610],[138610,138750],[138750,138910]]},{\"end\":139805,\"punc\":\"。\",\"start\":138910,\"text_seg\":\"好 的 好 的\",\"ts_list\":[[138910,139050],[139050,139210],[139210,139390],[139390,139805]]}],\"text\":\"嗯嗯，谁你从哪知道我的手机号的，你介绍一下，可以的，你介绍一下吧，透明就可以了，我说报名就可以抽奖吗？一万元可以过一次了，那我存两万能抽两次吗？最高一百八十八是吧，所以就百分百能够做的，怎么参加，怎么参加呀？好的好的，嗯，喂，他换了他。\",\"text_channel_two\":\"喂，你好，我是中行江苏分行这的客服代表呃，现在有个专属福利活动，想邀请您参加呢。哎，我给您介绍一下可以吗？呃，您是我行的，待发信，客户有预留过联系方式的。呃，像本次电话呢是系统自动呼出，我是看不到您号码的，您放心哈。你好，能听到吗？呃，来电是邀请您参加代发新客户资产提升活动的。呃，你只要报名活动且资产提升达标，就可以参与抽奖，有机会可以抽取最高一百八十八元的微信预减金呢数量有限，先到先得。呃，那具体我让客户经理给您介绍一下吧。啊，不好意思啊，我没太听清呃，您可以再说一下吗？啊，就是您报名活动后，需要您当月的日均金融资产呢比上个月提升一万元及以上。那次月是可以参与我们的抽奖的呃，就是报名活动后呢，你主要本月的月日期信用资产比上个月提升满一万元及以上。那次月即可抽奖是可以抽取三十到一百八十八元的v c v险金。呃，在活动期间，每位客户限参与一次呃参加本次活动达标哈，有机会抽取最低三十元，最高一百八十八元的微信遇险金啊，但是权益数量有限已完即止，还请抓紧参加。呃，本次活动奖品数量是三十万份，那就是数量有限，发完即止的那越早参加越容易领到权益啊。你好，能听到吗？呃，您可以登录中国银行手机银行首页搜索待发新资产提升呃，在页面报名活动后呢，当月的日行金融资产比上月提升一万元及以上就算达标了。呃，那具体我转接客户经理和您说好吗？好的，现在为您转接，请不要挂机喂喂。好的好的。\",\"wav_name\":\"stereo_output.mp3\"}";
//        JsonNode responseJson = objectMapper.readTree(s);
//        JsonNode stampSents = responseJson.get("stamp_sents");
//        List<AsrAnalyResult> stampSentsResults = com.alibaba.fastjson2.JSON.parseArray(stampSents.toString(), AsrAnalyResult.class);
//        JsonNode stampSentsChannelTwo = responseJson.get("stamp_sents_channel_two");
//        List<AsrAnalyResult> stampSentsChannelTwoResults = JSON.parseArray(stampSentsChannelTwo.toString(), AsrAnalyResult.class);
//
//        List<AsrAnalyResult> userAnalyResults =spliceStampTexts(stampSentsResults);
//        List<AsrAnalyResult> robotAnalyResults = spliceStampTexts(stampSentsChannelTwoResults);
//        String result = unionAnalyResult(userAnalyResults, robotAnalyResults);
//        return MessageBeanT.success(result);
//    }
//
//    /**
//     * 对录音文本组装为一个列表在进行整体排序
//     * @return
//     * @throws JsonProcessingException
//     */
//    @GetMapping("/get9")
//    public MessageBeanT get9(@RequestParam("filePath") String filePath,@RequestParam("type") Integer type) throws JsonProcessingException {
//        String s="";
//        if(type==1){
//            s="";
//        }else{
//            // 设置请求头
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//
//            // 构建请求体：添加文件资源
//            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//            body.add("file", new FileSystemResource(filePath)); // 关键参数：文件资源
//
//            // 创建请求实体
//            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//
//            // 发送POST请求到分析服务
//            ResponseEntity<String> response = restTemplate.exchange(
//                    addr,
//                    HttpMethod.POST,
//                    requestEntity,
//                    String.class
//            );
//            s=response.getBody();
//        }
//        JsonNode responseJson = objectMapper.readTree(s);
//        JsonNode stampSents = responseJson.get("stamp_sents");
//        List<AsrAnalyResult> stampSentsResults = com.alibaba.fastjson2.JSON.parseArray(stampSents.toString(), AsrAnalyResult.class);
//        JsonNode stampSentsChannelTwo = responseJson.get("stamp_sents_channel_two");
//        List<AsrAnalyResult> stampSentsChannelTwoResults = JSON.parseArray(stampSentsChannelTwo.toString(), AsrAnalyResult.class);
//
//        List<CallRecord> list = new ArrayList<>();
//        List<CallRecord> stampSentsResultsList = new ArrayList<>();
//        List<CallRecord> stampSentsChannelTwoResultsList = new ArrayList<>();
//        stampSentsResults.stream().forEach(asrAnalyResult -> {
//            stampSentsResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(false).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        stampSentsChannelTwoResults.stream().forEach(asrAnalyResult -> {
//            stampSentsChannelTwoResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(true).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        list.addAll(stampSentsResultsList);
//        list.addAll(stampSentsChannelTwoResultsList);
//        List<CallRecord> collect = list.stream().sorted((o1, o2) -> o1.getStart().compareTo(o2.getStart())).collect(Collectors.toList());
//
//
//        String jsonString = JSON.toJSONString(collect);
//        return MessageBeanT.success(jsonString);
//    }
//
//    /**
//     * 对录音文本组装为一个列表在进行整体排序
//     * @return
//     * @throws JsonProcessingException
//     */
//    @GetMapping("/get10")
//    public MessageBeanT get10(@RequestParam("filePath") String filePath,@RequestParam("type") Integer type) throws JsonProcessingException {
//        String s="";
//        if(type==1){
//            s="";
//        }else{
//            // 设置请求头
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//            headers.set(HttpHeaders.CACHE_CONTROL, "no-cache");
//            headers.set(HttpHeaders.ACCEPT, "*/*");
//            headers.set(HttpHeaders.ACCEPT_ENCODING, "gzip, deflate, br");
//            headers.set(HttpHeaders.CONNECTION, "keep-alive");
//
//            // 构建请求体：添加文件资源
//            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//            body.add("file", new FileSystemResource(filePath)); // 关键参数：文件资源
//
//            // 创建请求实体
//            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//
//            // 发送POST请求到分析服务
//            ResponseEntity<String> response = restTemplate.exchange(
//                    addr,
//                    HttpMethod.POST,
//                    requestEntity,
//                    String.class
//            );
//            s=response.getBody();
//        }
//        JsonNode responseJson = objectMapper.readTree(s);
//        JsonNode stampSents = responseJson.get("stamp_sents");
//        List<AsrAnalyResult> stampSentsResults = com.alibaba.fastjson2.JSON.parseArray(stampSents.toString(), AsrAnalyResult.class);
//        JsonNode stampSentsChannelTwo = responseJson.get("stamp_sents_channel_two");
//        List<AsrAnalyResult> stampSentsChannelTwoResults = JSON.parseArray(stampSentsChannelTwo.toString(), AsrAnalyResult.class);
//
//        List<CallRecord> list = new ArrayList<>();
//        List<CallRecord> stampSentsResultsList = new ArrayList<>();
//        List<CallRecord> stampSentsChannelTwoResultsList = new ArrayList<>();
//        stampSentsResults.stream().forEach(asrAnalyResult -> {
//            stampSentsResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(false).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        stampSentsChannelTwoResults.stream().forEach(asrAnalyResult -> {
//            stampSentsChannelTwoResultsList.add(new CallRecord().setCallContent(asrAnalyResult.getText_seg()).setRobot(true).setStart(asrAnalyResult.getStart()).setEnd(asrAnalyResult.getEnd()));
//        });
//        list.addAll(stampSentsResultsList);
//        list.addAll(stampSentsChannelTwoResultsList);
//        List<CallRecord> collect = list.stream().sorted((o1, o2) -> o1.getStart().compareTo(o2.getStart())).collect(Collectors.toList());
//
//
//        String jsonString = JSON.toJSONString(collect);
//        return MessageBeanT.success(jsonString);
//    }
//
//    public String unionAnalyResult(List<AsrAnalyResult> userAnalyResults, List<AsrAnalyResult> robotAnalyResults) {
//        List<CallRecord> callRecords = new ArrayList<>();
//        int userIndex=0,robotIndex=0;
//        for (int i=0;i<userAnalyResults.size()+robotAnalyResults.size();i++){
//            AsrAnalyResult userAnalyResult;
//            AsrAnalyResult robotAsrAnalyResult;
//            if (robotIndex==robotAnalyResults.size()&&userIndex<userAnalyResults.size()){
//                callRecords.add(new CallRecord().setCallContent(userAnalyResults.get(userIndex).getText_seg()).setRobot(false));
//                userIndex++;
//                continue;
//            }else if (userIndex==userAnalyResults.size()&&robotIndex<robotAnalyResults.size()) {
//                callRecords.add(new CallRecord().setCallContent(userAnalyResults.get(userIndex).getText_seg()).setRobot(true));
//                robotIndex++;
//                continue;
//            }else if (userIndex==userAnalyResults.size()&&robotIndex==robotAnalyResults.size()){
//                break;
//            }
//            userAnalyResult =userAnalyResults.get(userIndex);
//            robotAsrAnalyResult = robotAnalyResults.get(robotIndex);
//            if (robotIndex==0&&userIndex==0){
//                callRecords.add(new CallRecord().setCallContent(robotAsrAnalyResult.getText_seg()).setRobot(true));
//                callRecords.add(new CallRecord().setCallContent(userAnalyResult.getText_seg()).setRobot(false));
//                robotIndex++;
//                userIndex++;
//                continue;
//            }
//
//            if (userAnalyResult.getStart()>=robotAsrAnalyResult.getStart()){
//                callRecords.add(new CallRecord().setCallContent(robotAsrAnalyResult.getText_seg()).setRobot(true));
//                robotIndex++;
//            }else {
//                callRecords.add(new CallRecord().setCallContent(userAnalyResult.getText_seg()).setRobot(false));
//                userIndex++;
//            }
//        }
//        return JSON.toJSONString(callRecords);
//    }
//    /**
//     * 核心拼接方法：按规则处理单个StampSent列表
//     * @param originalList 原始未拼接的列表
//     * @return 拼接后的列表
//     */
//    public  List<AsrAnalyResult> spliceStampTexts(List<AsrAnalyResult> originalList) {
//        List<AsrAnalyResult> result = new ArrayList<>();
//        if (originalList == null || originalList.isEmpty()) {
//            return result;
//        }
//
//        // 步骤2：遍历排序后的列表，按规则拼接
//        AsrAnalyResult currentSpliced = new AsrAnalyResult(); // 临时保存正在拼接的元素
//        // 初始化第一个元素（深拷贝，避免修改原对象）
//        AsrAnalyResult first = originalList.get(0);
//        currentSpliced.setStart(first.getStart());
//        currentSpliced.setEnd(first.getEnd());
//        currentSpliced.setPunc(first.getPunc());
//        currentSpliced.setText_seg(first.getText_seg());
//
//        // 从第二个元素开始遍历
//        for (int i = 1; i < originalList.size(); i++) {
//            AsrAnalyResult next = originalList.get(i);
//
//            int i1 = currentSpliced.getEnd().intValue();
//            int i2= next.getStart().intValue();
//            // 判定2：若当前拼接元素的end == 下一个元素的start，触发拼接
//            if (next.getText_seg().contains("停 顿")||i1 == i2) {
//                // 拼接文本（保留原空格格式，用空格连接）
//                String newText = currentSpliced.getText_seg() + currentSpliced.getPunc() + next.getText_seg();
//                currentSpliced.setText_seg(newText);
//                // 更新end为下一个元素的end
//                currentSpliced.setEnd(next.getEnd());
//                // 标点取最后一个元素的（可选，此处保留原逻辑）
//                currentSpliced.setPunc(next.getPunc());
//
//                // 判定3：无法拼接（end≠start或start>end），加入结果后重置current
//            } else {
//                result.add(copyStampSent(currentSpliced));
//                currentSpliced = copyStampSent(next);
//            }
//            // 判定：若下一个元素自身start>end，直接终止当前拼接，加入结果后更新current
//            if (next.getStart() > next.getEnd()) {
//                result.add(copyStampSent(currentSpliced));
//                currentSpliced = copyStampSent(originalList.get(++i));      // 重置为当前异常元素
//            }
//        }
//
//        // 步骤3：加入最后一个正在拼接的元素
//        result.add(currentSpliced);
//        return result;
//    }
//    public static AsrAnalyResult copyStampSent(AsrAnalyResult source) {
//        AsrAnalyResult copy = new AsrAnalyResult();
//        copy.setStart(source.getStart());
//        copy.setEnd(source.getEnd());
//        copy.setPunc(source.getPunc());
//        copy.setText_seg(source.getText_seg());
//        return copy;
//    }
//
//}
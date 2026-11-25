package com.opinion.algorithm;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 基于情感词典的中文情感分析器
 *
 * 算法流程：
 * 1. 正向最大匹配分词（基于词典）
 * 2. 遍历分词序列，对每个情感词进行打分
 *    - 检查前方窗口内是否出现否定词 → 翻转极性
 *    - 检查前方窗口内是否出现程度副词 → 乘以权重系数
 * 3. 累加得分，根据阈值判定 正面 / 中性 / 负面
 * 4. 收集命中的情感词作为 emotion_word
 */
@Component
public class SentimentAnalyzer {

    /** 正面情感词及其基础分值 */
    private static final Map<String, Double> POSITIVE_WORDS = new HashMap<>();
    /** 负面情感词及其基础分值（存为负数） */
    private static final Map<String, Double> NEGATIVE_WORDS = new HashMap<>();
    /** 否定词集合 */
    private static final Set<String> NEGATION_WORDS = new HashSet<>();
    /** 程度副词及其倍率 */
    private static final Map<String, Double> DEGREE_WORDS = new HashMap<>();
    /** 所有词典词汇（用于分词） */
    private static final Set<String> DICTIONARY = new HashSet<>();
    /** 词典中最长词的长度 */
    private static int MAX_WORD_LEN = 1;

    private static final double POSITIVE_THRESHOLD = 1.0;
    private static final double NEGATIVE_THRESHOLD = -1.0;
    /** 否定词/程度副词的检查窗口（往前看几个词） */
    private static final int CONTEXT_WINDOW = 3;

    static {
        initPositiveWords();
        initNegativeWords();
        initNegationWords();
        initDegreeWords();
        buildDictionary();
    }

    // ==================== 正面词典 (~200) ====================
    private static void initPositiveWords() {
        String[] strong = {
            "突破", "卓越", "杰出", "辉煌", "领先", "顶尖", "一流", "权威",
            "里程碑", "世界第一", "国际领先", "重大突破", "重大成果", "重大进展",
            "历史性", "开创性", "革命性", "划时代", "前所未有"
        };
        String[] medium = {
            "优秀", "创新", "好评", "赞扬", "成功", "进步", "提升", "增长",
            "改善", "完善", "推动", "促进", "加强", "优化", "拓展", "深化",
            "合作", "共赢", "发展", "繁荣", "丰收", "丰硕", "显著", "良好",
            "积极", "有效", "高效", "先进", "精彩", "出色", "优异", "优良",
            "满意", "称赞", "肯定", "认可", "嘉奖", "表彰", "奖励", "荣誉",
            "获奖", "冠军", "第一", "夺冠", "金牌", "突出", "亮眼", "瞩目",
            "喜人", "可喜", "欣慰", "振奋", "鼓舞", "感动", "温暖", "贴心",
            "便利", "便捷", "惠及", "造福", "贡献", "奉献", "担当", "引领",
            "带动", "示范", "标杆", "典范", "楷模", "榜样", "佳绩", "佳话",
            "美谈", "传承", "弘扬", "崛起", "腾飞", "跨越", "升级", "转型",
            "蓬勃", "活力", "潜力", "前景", "希望", "光明", "辉煌", "璀璨",
            "壮丽", "宏伟", "雄伟", "盛大", "隆重", "圆满", "顺利", "平稳",
            "稳健", "扎实", "务实", "高质量", "高水平", "高标准", "高起点",
            "免费", "开放", "共享", "普惠", "公平", "公正", "透明", "规范",
            "科学", "理性", "客观", "专业", "严谨", "精准", "精细", "精湛",
            "一流", "顶级", "世界级", "国家级", "重点", "核心", "关键",
            "战略", "前沿", "尖端", "高端", "智能", "数字化", "现代化"
        };
        String[] mild = {
            "好", "棒", "赞", "妙", "美", "佳", "善", "优", "强", "新",
            "快", "多", "大", "高", "广", "深", "厚", "富", "盛", "旺",
            "喜悦", "欢乐", "愉快", "开心", "高兴", "快乐", "幸福", "甜蜜",
            "感恩", "感谢", "致敬", "点赞", "支持", "鼓励", "期待", "看好",
            "信心", "信赖", "信任", "尊重", "敬佩", "钦佩", "仰慕", "喝彩",
            "欢迎", "拥护", "赞同", "赞成", "称道", "推崇"
        };
        for (String w : strong) POSITIVE_WORDS.put(w, 3.0);
        for (String w : medium) POSITIVE_WORDS.put(w, 2.0);
        for (String w : mild)   POSITIVE_WORDS.put(w, 1.0);
    }

    // ==================== 负面词典 (~200) ====================
    private static void initNegativeWords() {
        String[] strong = {
            "造假", "腐败", "贪污", "丑闻", "暴力", "恐怖", "灾难", "惨剧",
            "崩溃", "瘫痪", "死亡", "伤亡", "惨烈", "恶劣", "恶性", "严重",
            "触目惊心", "骇人听闻", "令人发指", "天理不容", "罪大恶极",
            "草菅人命", "丧心病狂"
        };
        String[] medium = {
            "泄露", "泄密", "纠纷", "不满", "愤怒", "失败", "下降", "下滑",
            "衰退", "萎缩", "亏损", "损失", "浪费", "滥用", "违规", "违法",
            "违纪", "处分", "处罚", "罚款", "警告", "批评", "谴责", "质疑",
            "投诉", "举报", "曝光", "揭露", "抗议", "抵制", "反对", "拒绝",
            "争议", "矛盾", "冲突", "对立", "分裂", "混乱", "动荡", "危机",
            "风险", "隐患", "漏洞", "缺陷", "弊端", "问题", "困难", "困境",
            "瓶颈", "障碍", "阻碍", "制约", "束缚", "压制", "打压", "欺凌",
            "歧视", "偏见", "不公", "不平", "委屈", "冤枉", "诬陷", "诽谤",
            "造谣", "谣言", "虚假", "欺诈", "欺骗", "误导", "忽悠", "套路",
            "剥削", "压榨", "侵害", "侵犯", "侵权", "窃取", "盗用", "抄袭",
            "学术不端", "数据造假", "论文造假", "学术造假", "弄虚作假",
            "敷衍了事", "推诿扯皮", "形式主义", "官僚主义",
            "闯入", "骚扰", "威胁", "恐吓", "勒索", "敲诈",
            "故障", "事故", "失误", "差错", "疏忽", "过失", "涨价"
        };
        String[] mild = {
            "差", "烂", "糟", "坏", "弱", "低", "少", "小", "短", "浅",
            "难", "慢", "苦", "累", "烦", "闷", "忧", "愁", "悲", "惨",
            "担忧", "焦虑", "紧张", "不安", "恐惧", "害怕", "惊恐", "惊慌",
            "失望", "沮丧", "郁闷", "无奈", "无力", "疲惫", "厌倦", "厌烦",
            "反感", "排斥", "抱怨", "牢骚", "吐槽", "讽刺", "嘲讽", "嘲笑",
            "讥笑", "冷漠", "麻木", "消极", "悲观", "灰心", "丧气"
        };
        for (String w : strong) NEGATIVE_WORDS.put(w, -3.0);
        for (String w : medium) NEGATIVE_WORDS.put(w, -2.0);
        for (String w : mild)   NEGATIVE_WORDS.put(w, -1.0);
    }

    // ==================== 否定词典 (~30) ====================
    private static void initNegationWords() {
        String[] words = {
            "不", "不是", "不能", "不会", "不可", "不要", "不再", "不曾",
            "没", "没有", "没能", "未", "未能", "未曾", "无", "无法", "无力",
            "非", "否", "别", "莫", "勿", "休", "毫无", "并非", "绝非",
            "从未", "决不", "并不", "毫不", "尚未"
        };
        Collections.addAll(NEGATION_WORDS, words);
    }

    // ==================== 程度副词典 (~40) ====================
    private static void initDegreeWords() {
        String[] extreme = {"极其", "极为", "极度", "万分", "无比"};
        String[] very = {"非常", "十分", "特别", "格外", "尤其", "尤为", "相当", "颇为", "颇", "甚为"};
        String[] more = {"很", "挺", "蛮", "比较", "较为", "较", "更加", "更为", "更", "越发", "愈加", "愈发"};
        String[] slight = {"有点", "有些", "稍微", "稍", "略微", "略", "一点", "一些", "几分"};
        String[] over = {"过于", "过分", "太", "太过"};

        for (String w : extreme) DEGREE_WORDS.put(w, 2.5);
        for (String w : very)    DEGREE_WORDS.put(w, 2.0);
        for (String w : more)    DEGREE_WORDS.put(w, 1.5);
        for (String w : slight)  DEGREE_WORDS.put(w, 0.7);
        for (String w : over)    DEGREE_WORDS.put(w, 1.8);
    }

    /** 将所有词典词汇合并用于分词 */
    private static void buildDictionary() {
        DICTIONARY.addAll(POSITIVE_WORDS.keySet());
        DICTIONARY.addAll(NEGATIVE_WORDS.keySet());
        DICTIONARY.addAll(NEGATION_WORDS);
        DICTIONARY.addAll(DEGREE_WORDS.keySet());
        for (String w : DICTIONARY) {
            if (w.length() > MAX_WORD_LEN) {
                MAX_WORD_LEN = w.length();
            }
        }
    }

    /**
     * 对文本进行情感分析
     * @param text 待分析文本（title + summary 拼接）
     * @return 分析结果
     */
    public SentimentResult analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SentimentResult("中性", 0.0, Collections.emptyList());
        }

        List<String> words = segment(text);
        double totalScore = 0.0;
        List<String> hitEmotionWords = new ArrayList<>();

        for (int i = 0; i < words.size(); i++) {
            String word = words.get(i);
            Double baseScore = null;

            if (POSITIVE_WORDS.containsKey(word)) {
                baseScore = POSITIVE_WORDS.get(word);
            } else if (NEGATIVE_WORDS.containsKey(word)) {
                baseScore = NEGATIVE_WORDS.get(word);
            }

            if (baseScore != null) {
                double score = baseScore;
                boolean negated = false;
                double degreeMultiplier = 1.0;

                int windowStart = Math.max(0, i - CONTEXT_WINDOW);
                for (int j = windowStart; j < i; j++) {
                    String prevWord = words.get(j);
                    if (NEGATION_WORDS.contains(prevWord)) {
                        negated = !negated;
                    }
                    if (DEGREE_WORDS.containsKey(prevWord)) {
                        degreeMultiplier = DEGREE_WORDS.get(prevWord);
                    }
                }

                score = score * degreeMultiplier;
                if (negated) {
                    score = -score;
                }

                totalScore += score;
                if (!hitEmotionWords.contains(word)) {
                    hitEmotionWords.add(word);
                }
            }
        }

        String sentiment;
        if (totalScore > POSITIVE_THRESHOLD) {
            sentiment = "正面";
        } else if (totalScore < NEGATIVE_THRESHOLD) {
            sentiment = "负面";
        } else {
            sentiment = "中性";
        }

        return new SentimentResult(sentiment, totalScore, hitEmotionWords);
    }

    /**
     * 正向最大匹配中文分词
     * 优先匹配词典中的长词，未匹配的单字也保留（可能是单字情感词如"好""差"）
     */
    private List<String> segment(String text) {
        List<String> result = new ArrayList<>();
        int i = 0;
        int len = text.length();

        while (i < len) {
            char c = text.charAt(i);
            if (!isChinese(c) && !Character.isLetterOrDigit(c)) {
                i++;
                continue;
            }

            boolean matched = false;
            int maxLen = Math.min(MAX_WORD_LEN, len - i);
            for (int size = maxLen; size >= 2; size--) {
                String candidate = text.substring(i, i + size);
                if (DICTIONARY.contains(candidate)) {
                    result.add(candidate);
                    i += size;
                    matched = true;
                    break;
                }
            }

            if (!matched) {
                String singleChar = String.valueOf(c);
                if (DICTIONARY.contains(singleChar)) {
                    result.add(singleChar);
                }
                i++;
            }
        }

        return result;
    }

    private boolean isChinese(char c) {
        return c >= '\u4e00' && c <= '\u9fff';
    }
}

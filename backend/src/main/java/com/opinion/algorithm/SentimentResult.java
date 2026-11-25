package com.opinion.algorithm;

import java.util.List;

/**
 * 情感分析结果
 */
public class SentimentResult {

    /** 情感极性：正面 / 中性 / 负面 */
    private String sentiment;

    /** 情感得分（正值为正面倾向，负值为负面倾向） */
    private double score;

    /** 命中的情感关键词列表 */
    private List<String> emotionWords;

    public SentimentResult(String sentiment, double score, List<String> emotionWords) {
        this.sentiment = sentiment;
        this.score = score;
        this.emotionWords = emotionWords;
    }

    public String getSentiment() {
        return sentiment;
    }

    public double getScore() {
        return score;
    }

    public List<String> getEmotionWords() {
        return emotionWords;
    }

    public String getEmotionWordStr() {
        if (emotionWords == null || emotionWords.isEmpty()) {
            return "";
        }
        return String.join(",", emotionWords);
    }
}

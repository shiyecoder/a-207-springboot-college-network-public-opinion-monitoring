package com.opinion.entity;

import java.util.Date;

/**
 * 舆情数据实体类
 */
public class OpinionData {

    /** 舆情数据ID */
    private Long id;

    /** 平台类型 */
    private String platformType;

    /** 平台名称 */
    private String platform;

    /** 标题 */
    private String title;

    /** 摘要 */
    private String summary;

    /** 来源链接 */
    private String sourceUrl;

    /** 发布时间 */
    private Date publishTime;

    /** 情感倾向 */
    private String sentiment;

    /** 发布者 */
    private String publisher;

    /** 认证类型 */
    private String authType;

    /** 作者 */
    private String author;

    /** 原始作者 */
    private String originalAuthor;

    /** 关键词 */
    private String keywords;

    /** 发布地区 */
    private String publishArea;

    /** 提及地区 */
    private String mentionArea;

    /** 阅读数 */
    private Integer readCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论数 */
    private Integer commentCount;

    /** 转发数 */
    private Integer forwardCount;

    /** 粉丝数 */
    private Integer fansCount;

    /** 情感关键词 */
    private String emotionWord;

    /** IP归属地 */
    private String ipLocation;

    /** 分析词 */
    private String analysisWord;

    /** 所属高校ID */
    private Long universityId;

    /** 创建时间 */
    private Date createTime;

    // ========== 非数据库字段 ==========

    /** 高校名称（非数据库字段） */
    private String universityName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlatformType() {
        return platformType;
    }

    public void setPlatformType(String platformType) {
        this.platformType = platformType;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getOriginalAuthor() {
        return originalAuthor;
    }

    public void setOriginalAuthor(String originalAuthor) {
        this.originalAuthor = originalAuthor;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getPublishArea() {
        return publishArea;
    }

    public void setPublishArea(String publishArea) {
        this.publishArea = publishArea;
    }

    public String getMentionArea() {
        return mentionArea;
    }

    public void setMentionArea(String mentionArea) {
        this.mentionArea = mentionArea;
    }

    public Integer getReadCount() {
        return readCount;
    }

    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getForwardCount() {
        return forwardCount;
    }

    public void setForwardCount(Integer forwardCount) {
        this.forwardCount = forwardCount;
    }

    public Integer getFansCount() {
        return fansCount;
    }

    public void setFansCount(Integer fansCount) {
        this.fansCount = fansCount;
    }

    public String getEmotionWord() {
        return emotionWord;
    }

    public void setEmotionWord(String emotionWord) {
        this.emotionWord = emotionWord;
    }

    public String getIpLocation() {
        return ipLocation;
    }

    public void setIpLocation(String ipLocation) {
        this.ipLocation = ipLocation;
    }

    public String getAnalysisWord() {
        return analysisWord;
    }

    public void setAnalysisWord(String analysisWord) {
        this.analysisWord = analysisWord;
    }

    public Long getUniversityId() {
        return universityId;
    }

    public void setUniversityId(Long universityId) {
        this.universityId = universityId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUniversityName() {
        return universityName;
    }

    public void setUniversityName(String universityName) {
        this.universityName = universityName;
    }
}

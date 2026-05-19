package com.taobao.assistant.service.search;

import java.util.List;

public interface WebSearchService {

    /**
     * 搜索电商平台商品
     * @param keyword 搜索关键词
     * @param platform 平台(taobao/tmall/jd/pinduoduo)，null表示全部
     * @param limit 返回数量
     * @return 搜索结果列表
     */
    List<SearchResult> searchProducts(String keyword, String platform, int limit);

    class SearchResult {
        private String title;
        private String url;
        private String snippet;
        private String thumbnailUrl;
        private String platform;

        public SearchResult() {}

        public SearchResult(String title, String url, String snippet, String thumbnailUrl, String platform) {
            this.title = title;
            this.url = url;
            this.snippet = snippet;
            this.thumbnailUrl = thumbnailUrl;
            this.platform = platform;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public String getSnippet() { return snippet; }
        public void setSnippet(String snippet) { this.snippet = snippet; }
        public String getThumbnailUrl() { return thumbnailUrl; }
        public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
        public String getPlatform() { return platform; }
        public void setPlatform(String platform) { this.platform = platform; }
    }
}

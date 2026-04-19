package com.zhaopf.webdav.model;

public class ServerConfig {
    private final String url;
    private final String account;
    private final String password;

    public ServerConfig(String url, String account, String password) {
        this.url = normalizeUrl(url);
        this.account = account;
        this.password = password;
    }

    private static String normalizeUrl(String url) {
        if (url == null || url.trim().isEmpty()) return "";
        url = url.trim();
        return url.endsWith("/") ? url : url + "/";
    }

    public String getUrl() { return url; }
    public String getAccount() { return account; }
    public String getPassword() { return password; }
}

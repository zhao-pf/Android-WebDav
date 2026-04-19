package com.zhaopf.webdav.model;

import com.thegrizzlylabs.sardineandroid.DavResource;

import java.util.Date;

public class WebDavFile {
    private final String name;
    private final String path;
    private final boolean directory;
    private final long size;
    private final Date lastModified;
    private final String contentType;

    public WebDavFile(DavResource resource) {
        this.name = resource.getName();
        this.path = resource.getPath();
        this.directory = resource.isDirectory();
        this.contentType = resource.getContentType();
        Long len = resource.getContentLength();
        this.size = (len != null) ? len : -1;
        this.lastModified = resource.getModified();
    }

    public String getName() { return name; }
    public String getPath() { return path; }
    public boolean isDirectory() { return directory; }
    public long getSize() { return size; }
    public Date getLastModified() { return lastModified; }
    public String getContentType() { return contentType; }
}

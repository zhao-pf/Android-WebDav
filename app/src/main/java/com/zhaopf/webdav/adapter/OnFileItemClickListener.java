package com.zhaopf.webdav.adapter;

import com.zhaopf.webdav.model.WebDavFile;

public interface OnFileItemClickListener {
    void onFileClick(WebDavFile file);
    void onFileLongClick(WebDavFile file);
}

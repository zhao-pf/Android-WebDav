package com.zhaopf.webdav.callback;

public interface Callback<T> {
    void onSuccess(T result);
    void onFailure(String message);
}

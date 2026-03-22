package com.myupport.mylibrary;

import androidx.annotation.NonNull;

/**
 * Sample API published in the :library AAR.
 */
public final class LibraryGreeting {

    private LibraryGreeting() {
    }

    @NonNull
    public static String hello() {
        return "Hello from my-library";
    }
}

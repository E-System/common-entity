package com.es.lib.entity.model.file;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Path type
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public enum FileStoreMode {
    /**
     * For stored files
     */
    PERSISTENT(null),
    /**
     * For temporary upload files
     */
    TEMPORARY("temporary"),
    /**
     * For internal usage (email send, etc....)
     */
    SYSTEM("system");

    private final String prefix;
}
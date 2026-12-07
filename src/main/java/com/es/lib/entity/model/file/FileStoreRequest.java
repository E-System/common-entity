package com.es.lib.entity.model.file;

import com.es.lib.common.client.ClientInfo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/**
 * File store request data
 *
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 17.03.18
 */
@Getter
@ToString
@RequiredArgsConstructor
public class FileStoreRequest {

    private final String id;
    private final boolean generateEmpty;
    private final Thumb thumb;
    private final ClientInfo clientInfo;

    public FileStoreRequest(String id, boolean generateEmpty, Thumb thumb) {
        this(id, generateEmpty, thumb, null);
    }
}

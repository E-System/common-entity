/*
 * Copyright 2016 E-System LLC
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package com.es.lib.entity.model.file;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * Thumb generate info
 *
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 17.03.18
 */
@Getter
@ToString
@RequiredArgsConstructor
public class Thumb {

    public static final int DEFAULT_WIDTH = 128;
    public static final int DEFAULT_HEIGHT = 128;

    private final int width;
    private final int height;

    public Thumb() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public boolean isDefaultSize() {
        return getWidth() == DEFAULT_WIDTH && getHeight() == DEFAULT_HEIGHT;
    }

    public static Thumb extract(boolean need, String tw, String th) {
        if (!need) {
            return null;
        }
        Integer w = toInt(tw);
        Integer h = toInt(th);
        if (w == null && h == null) {
            w = DEFAULT_WIDTH;
            h = DEFAULT_HEIGHT;
        } else {
            if (w == null) {
                w = h;
            } else if (h == null) {
                h = w;
            }
        }
        return new Thumb(w, h);
    }

    public static Thumb extract(Map<String, String> params) {
        return extract(
            params.containsKey("thumb"),
            params.get("tw"),
            params.get("th")
        );
    }

    private static Integer toInt(String str) {
        if (str == null) {
            return null;
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException var3) {
            return null;
        }
    }
}

/*
 * Copyright 2018 E-System LLC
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
package com.es.lib.entity.util

import com.es.lib.entity.iface.file.IFileStore
import com.es.lib.entity.model.file.FileParts
import com.es.lib.entity.model.file.FileStoreMode
import com.es.lib.entity.model.file.TemporaryFileStore
import spock.lang.Specification
import spock.lang.TempDir

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 17.03.2018
 */
class FileStoreUtilSpec extends Specification {

    @TempDir
    File tempDir

    static class DummyFileStore implements IFileStore {
        String filePath
        String fileName
        String fileExt
        long crc32
        long size
        String mime
        Map<String, String> attributes = [:]
        boolean deleted
        Long id
        String getFullName() { fileName + "." + fileExt }
    }

    def "IsMime"() {
        expect:
        FileStoreUtil.isMime(mime, part) == result
        where:
        mime                | part    || result
        null                | null     | false
        ""                  | ""       | true
        "application/image" | "image"  | true
        "application/image" | "image2" | false
    }

    def "IsImage"() {
        expect:
        FileStoreUtil.isImage("image/png")
        !FileStoreUtil.isImage("octet/stream")
    }

    def "GetPathPart"() {
        expect:
        FileStoreUtil.getPathPart("text") == File.separator + "text"
    }

    def "GetLocalPath"() {
        when:
        def path = FileStoreUtil.getLocalPath("prefix", null, "name", "ext")
        then:
        path.startsWith(FileStoreUtil.getPathPart("prefix"))
        !path.contains("/null/")
        path.endsWith("name.ext")
    }

    def "GetLocalPath with scope"() {
        when:
        def path = FileStoreUtil.getLocalPath("prefix", "null", "name", "ext")
        then:
        path.startsWith(FileStoreUtil.getPathPart("prefix"))
        path.contains("/null/")
        path.endsWith("name.ext")
    }

    def "ExtractFileParts"() {
        when:
        def result = FileStoreUtil.extractFileParts("asd.ext")
        then:
        result != null
        result.fileName == 'asd'
        result.ext == 'ext'
    }

    def "ExtractFileParts without extension"() {
        when:
        def result = FileStoreUtil.extractFileParts("asd")
        then:
        result != null
        result.fileName == 'asd'
        result.ext == ''
    }

    def "TemporaryFileStore and FileStoreUtil file operations"() {
        given:
        String basePath = tempDir.absolutePath
        byte[] testData = "Hello Common Entity File Store".bytes

        when: "createTemporary from bytes"
        def tempFile = FileStoreUtil.createTemporary(basePath, testData, "txt", FileStoreMode.TEMPORARY, "testScope", null)

        then:
        tempFile != null
        tempFile.file.exists()
        tempFile.file.length() == testData.length
        tempFile.ext == "txt"
        tempFile.mode == FileStoreMode.TEMPORARY
        tempFile.fullName.endsWith(".txt")
        tempFile.getModeRelativePath() != null
        !tempFile.isImage()
        tempFile.base64Path != null
        tempFile.toString().contains("path=")

        when: "toStore from TemporaryFileStore"
        def stored = FileStoreUtil.toStore(basePath, "permScope", tempFile, { new DummyFileStore() }, null)

        then:
        stored != null
        new File(basePath, stored.filePath).exists()
        stored.fileName == tempFile.baseName
        stored.fileExt == tempFile.ext

        when: "copyInStore"
        def copied = FileStoreUtil.copyInStore(basePath, "copiedScope", stored, { new DummyFileStore() }, null)

        then:
        copied != null
        new File(basePath, copied.filePath).exists()
        copied.fileName == stored.fileName

        when: "toStore from byte[]"
        def directStored = FileStoreUtil.toStore(basePath, "directScope", 100L, testData.length, "direct", "txt", "text/plain", testData, { new DummyFileStore() }, null)

        then:
        directStored != null
        new File(basePath, directStored.filePath).exists()
        directStored.fileName == "direct"

        when: "fromStore"
        def decoded = FileStoreUtil.fromStore(tempFile.base64Path, { new DummyFileStore() })

        then:
        decoded.filePath == tempFile.path

        when: "copyContent"
        def baos = new ByteArrayOutputStream()
        FileStoreUtil.copyContent(new File(basePath, directStored.filePath), baos)

        then:
        baos.toByteArray() == testData
    }

    def "createTemporary from Path, InputStream, and moveTo"() {
        given:
        String basePath = tempDir.absolutePath
        File srcFile = new File(tempDir, "source.txt")
        srcFile.text = "Sample stream content"

        when: "createTemporary from Path"
        def fromPath = FileStoreUtil.createTemporary(basePath, srcFile.toPath(), FileStoreMode.TEMPORARY, "scope1", null)

        then:
        fromPath != null
        fromPath.file.exists()

        when: "createTemporary from InputStream"
        def fromStream = FileStoreUtil.createTemporary(basePath, new ByteArrayInputStream("Stream data".bytes), "txt", 11L, FileStoreMode.TEMPORARY, "scope2", null)

        then:
        fromStream != null
        fromStream.size == 11L

        when: "moveTo with deleteOriginal = true"
        File orig = fromPath.file
        def moved = FileStoreUtil.moveTo(fromPath, basePath, FileStoreMode.PERSISTENT, "movedScope", true)

        then:
        new File(moved.fullPath).exists()
        !orig.exists()

        when: "createTemporary null handling"
        def nullRes1 = FileStoreUtil.createTemporary(basePath, (byte[]) null, "txt", FileStoreMode.TEMPORARY, "s", null)
        def nullRes2 = FileStoreUtil.createTemporary(basePath, (InputStream) null, "txt", 0L, FileStoreMode.TEMPORARY, "s", null)
        def nullRes3 = FileStoreUtil.createTemporary(basePath, (java.nio.file.Path) null, FileStoreMode.TEMPORARY, "s", null)

        then:
        nullRes1 == null
        nullRes2 == null
        nullRes3 == null
    }

}

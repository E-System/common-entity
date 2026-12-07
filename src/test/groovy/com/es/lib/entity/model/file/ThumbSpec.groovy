package com.es.lib.entity.model.file

import spock.lang.Specification

class ThumbSpec extends Specification {

    def "Constructors, defaults and properties"() {
        given:
        def defaultThumb = new Thumb()
        def customThumb = new Thumb(200, 300)

        expect:
        defaultThumb.width == Thumb.DEFAULT_WIDTH
        defaultThumb.height == Thumb.DEFAULT_HEIGHT
        defaultThumb.isDefaultSize()

        customThumb.width == 200
        customThumb.height == 300
        !customThumb.isDefaultSize()
        customThumb.toString().contains("width=200")
    }

    def "Extract thumb logic"() {
        expect:
        Thumb.extract(false, "100", "100") == null

        when:
        def t1 = Thumb.extract(true, null, null)
        then:
        t1.width == Thumb.DEFAULT_WIDTH
        t1.height == Thumb.DEFAULT_HEIGHT

        when:
        def t2 = Thumb.extract(true, "150", null)
        then:
        t2.width == 150
        t2.height == 150

        when:
        def t3 = Thumb.extract(true, null, "250")
        then:
        t3.width == 250
        t3.height == 250

        when:
        def t4 = Thumb.extract(true, "invalid", "invalid")
        then:
        t4.width == Thumb.DEFAULT_WIDTH
        t4.height == Thumb.DEFAULT_HEIGHT

        when:
        def t5 = Thumb.extract([thumb: "true", tw: "80", th: "90"])
        then:
        t5.width == 80
        t5.height == 90

        when:
        def t6 = Thumb.extract([:])
        then:
        t6 == null
    }

    def "FileStoreMode, FileStorePath, FileStoreRequest"() {
        given:
        def path = new FileStorePath("/base/", "sub/file.txt")
        def request1 = new FileStoreRequest("id1", true, new Thumb())
        def request2 = new FileStoreRequest("id2", false, new Thumb(), null)

        expect:
        FileStoreMode.PERSISTENT.prefix == null
        FileStoreMode.TEMPORARY.prefix == "temporary"
        FileStoreMode.SYSTEM.prefix == "system"

        path.basePath == "/base/"
        path.path == "sub/file.txt"
        path.getFullPath() == "/base/sub/file.txt"
        path.toString().contains("basePath=/base/")

        request1.id == "id1"
        request1.generateEmpty
        request1.thumb != null
        request1.clientInfo == null
        request1.toString().contains("id=id1")

        request2.id == "id2"
        !request2.generateEmpty
    }
}

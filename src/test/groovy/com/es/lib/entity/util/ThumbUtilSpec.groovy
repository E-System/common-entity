package com.es.lib.entity.util

import com.es.lib.entity.iface.file.IFileStore
import com.es.lib.entity.iface.file.code.IFileStoreAttributes
import com.es.lib.entity.model.file.Thumb
import spock.lang.Specification
import spock.lang.TempDir

import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import java.nio.file.Files

class ThumbUtilSpec extends Specification {

    @TempDir
    File tempDir

    private File createTestImage(String name, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        File file = new File(tempDir, name)
        ImageIO.write(image, "png", file)
        return file
    }

    def "ImageSizeUtil tests"() {
        given:
        def imgFile = createTestImage("test.png", 60, 40)
        byte[] bytes = Files.readAllBytes(imgFile.toPath())

        when:
        def fromPath = ImageSizeUtil.get(imgFile.toPath())
        def fromBytes = ImageSizeUtil.get(bytes)
        def fromStream = ImageSizeUtil.get(new ByteArrayInputStream(bytes))
        def fromInvalidBytes = ImageSizeUtil.get(new byte[10])
        def fromInvalidPath = ImageSizeUtil.get(new File(tempDir, "non_existing.png").toPath())

        then:
        fromPath[IFileStoreAttributes.Image.WIDTH] == "60"
        fromPath[IFileStoreAttributes.Image.HEIGHT] == "40"
        fromPath[IFileStoreAttributes.Image.VERTICAL] == "false"

        fromBytes == fromPath
        fromStream == fromPath
        fromInvalidBytes.isEmpty()
        fromInvalidPath.isEmpty()
    }

    def "FileStoreImageUtil tests"() {
        given:
        def imgFile = createTestImage("test_fs.png", 40, 80)
        byte[] bytes = Files.readAllBytes(imgFile.toPath())
        def fileStore = Mock(IFileStore)
        Map<String, String> attrs = [:]
        fileStore.getMime() >> "image/png"
        fileStore.getAttributes() >> attrs

        when:
        FileStoreImageUtil.processAttributes(fileStore, imgFile.toPath())
        then:
        attrs[IFileStoreAttributes.Image.IMAGE] == "true"
        attrs[IFileStoreAttributes.Image.WIDTH] == "40"
        attrs[IFileStoreAttributes.Image.HEIGHT] == "80"
        attrs[IFileStoreAttributes.Image.VERTICAL] == "true"

        when:
        attrs.clear()
        FileStoreImageUtil.processAttributes(fileStore, bytes)
        then:
        attrs[IFileStoreAttributes.Image.IMAGE] == "true"
        attrs[IFileStoreAttributes.Image.WIDTH] == "40"
        attrs[IFileStoreAttributes.Image.HEIGHT] == "80"

        when: "non-image fileStore"
        def nonImgStore = Mock(IFileStore)
        Map<String, String> nonAttrs = [:]
        nonImgStore.getMime() >> "application/pdf"
        nonImgStore.getAttributes() >> nonAttrs
        FileStoreImageUtil.processAttributes(nonImgStore, bytes)
        then:
        nonAttrs.isEmpty()
    }

    def "ThumbUtil generate scenarios"() {
        given:
        def imgFile = createTestImage("orig.png", 50, 50)
        def generator = Mock(ThumbUtil.Generator)

        when: "thumb is null"
        def resNull = ThumbUtil.generate(imgFile, null, null, generator)
        then:
        resNull.is(imgFile)

        when: "target already exists"
        def defaultThumb = new Thumb()
        def target = new File(tempDir, "orig.thumb.png")
        target.text = "already exists"
        def resExisting = ThumbUtil.generate(imgFile, defaultThumb, null, generator)
        then:
        resExisting == target
        0 * generator.process(_, _, _, _)

        when: "requested thumb is larger than original"
        target.delete()
        def largeThumb = new Thumb(200, 200)
        def resLarge = ThumbUtil.generate(imgFile, largeThumb, null, generator)
        then:
        resLarge.exists()
        resLarge.length() == imgFile.length()
        0 * generator.process(_, _, _, _)

        when: "generator is called when thumb is smaller"
        def smallThumb = new Thumb(25, 25)
        def smallTarget = new File(tempDir, "orig.thumb_25_25.png")
        smallTarget.delete()
        ThumbUtil.generate(imgFile, smallThumb, null, generator)
        then:
        1 * generator.process(_, _, _, _)

        when: "generator throws IOException"
        smallTarget.delete()
        def failingGenerator = Mock(ThumbUtil.Generator)
        failingGenerator.process(_, _, _, _) >> { throw new IOException("fail") }
        def fallbackRes = ThumbUtil.generate(imgFile, smallThumb, null, failingGenerator)
        then:
        fallbackRes.is(imgFile)
    }
}

package com.es.lib.entity

import com.es.lib.entity.iface.IBlockedFromDate
import spock.lang.Specification

class PrimaryKeyAndEntitySpec extends Specification {

    static class SampleEntity extends AbstractEntity<Long> implements IBlockedFromDate {
        Date dateBlocked
        @Override
        Long getId() { return super.getId() }
    }

    static class NoStringConstructorIdEntity implements IPrimaryKey<Number> {
        @Override
        Number getId() { return null }
        @Override
        void setId(Number id) {}
    }

    def "AbstractEntity and IPrimaryKey contract"() {
        given:
        def e1 = new SampleEntity()
        e1.setId(10L)
        def e2 = new SampleEntity()
        e2.setId(10L)
        def e3 = new SampleEntity()
        e3.setId(20L)
        def e4 = new SampleEntity()

        expect:
        e1.getId() == 10L
        e1 == e2
        e1.hashCode() == e2.hashCode()
        e1 != e3
        e1 != e4
        e4 != e1
        e1 != null
        e1 != "some string"
        e1.toString().contains("SampleEntity[ id=10 ]")

        e4.hashCode() == 0
        e4 == new SampleEntity()
    }

    def "PKeys and IPrimaryKey static helpers"() {
        given:
        def e1 = new SampleEntity()
        e1.setId(1L)
        def e2 = new SampleEntity()
        e2.setId(2L)
        def eNull = new SampleEntity()

        expect:
        PKeys.id(e1) == 1L
        PKeys.id((IPrimaryKey) null) == null
        PKeys.id([e1, e2]) == [1L, 2L]
        PKeys.idExist(e1)
        !PKeys.idExist(eNull)
        !PKeys.idExist(null)

        IPrimaryKey.getNullOrId(e1) == 1L
        IPrimaryKey.getNullOrId((IPrimaryKey) null) == null
        IPrimaryKey.isManaged(e1)
        !IPrimaryKey.isManaged(eNull)
        IPrimaryKey.getIds([e1, e2]) == [1L, 2L]
    }

    def "IdConstructor reflection lookups"() {
        when:
        def constructor = IdConstructor.get(SampleEntity, { new RuntimeException("error") })

        then:
        constructor != null
        constructor.newInstance("123") == 123L

        when:
        IdConstructor.get(NoStringConstructorIdEntity, { new IllegalStateException("no string constructor") })

        then:
        thrown(IllegalStateException)
    }

    def "IBlockedFromDate default methods"() {
        given:
        def entity = new SampleEntity()

        expect:
        !entity.isBlocked()
        entity.getDateBlocked() == null

        when:
        entity.setBlocked(true)
        then:
        entity.isBlocked()
        entity.getDateBlocked() != null

        when:
        entity.setBlocked(false)
        then:
        !entity.isBlocked()
        entity.getDateBlocked() == null
    }
}

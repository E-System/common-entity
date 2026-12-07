package com.es.lib.entity.result

import spock.lang.Specification

class TotalCountSpec extends Specification {

    def "Constructors, getters, setters, equals, hashCode, toString"() {
        given:
        def tc1 = new TotalCount()
        tc1.setId(10L)
        tc1.setCount(5L)

        def tc2 = new TotalCount(10L, 5L)
        def tc3 = new TotalCount(20L, 5L)

        expect:
        tc1.getId() == 10L
        tc1.getCount() == 5L
        tc1 == tc2
        tc1.hashCode() == tc2.hashCode()
        tc1 != tc3
        tc1.toString().contains("id=10")
        tc1.toString().contains("count=5")
    }
}

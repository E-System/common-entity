/*
 * Copyright (c) E-System LLC - All Rights Reserved
 * Unauthorized copying of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 *
 * Written by E-System team (https://ext-system.com), 2018
 */

package com.es.lib.entity.type.geo

import org.hibernate.engine.spi.SharedSessionContractImplementor
import spock.lang.Specification

import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types

class GeoPointSpec extends Specification {

    def "Constructors, getters, setters and coordinates manipulation"() {
        given:
        def p = new GeoPoint()
        p.setX(10.5)
        p.setY(20.5)

        expect:
        p.getX() == 10.5
        p.getY() == 20.5
        p.getValue() == "(10.5,20.5)"
        p.getSimpleValue() == "10.5,20.5"

        when:
        p.translate(1, 2)
        then:
        p.getX() == 11.5
        p.getY() == 22.5

        when:
        p.translate(0.5d, 0.5d)
        then:
        p.getX() == 12.0
        p.getY() == 23.0

        when:
        p.move(1, 2)
        then:
        p.getX() == 1.0
        p.getY() == 2.0

        when:
        p.move(5.5d, 6.5d)
        then:
        p.getX() == 5.5
        p.getY() == 6.5

        when:
        p.setLocation(7, 8)
        then:
        p.getX() == 7.0
        p.getY() == 8.0

        when:
        p.setLocation(new GeoPoint(9.9, 8.8))
        then:
        p.getX() == 9.9
        p.getY() == 8.8

        when:
        p.setSimpleValue("ignored")
        then:
        noExceptionThrown()
    }

    def "String parsing and serialization"() {
        given:
        def p1 = new GeoPoint("(55.75,37.61)")
        def p2 = new GeoPoint("55.75,37.61")

        expect:
        p1.getX() == 55.75
        p1.getY() == 37.61
        p2.getX() == 55.75
        p2.getY() == 37.61
        p1 == p2
        p1.hashCode() == p2.hashCode()
        p1.toString().contains("x=55.75, y=37.61")
        p1 != null
        p1 != "other object"
    }

    def "Byte serialization and deserialization"() {
        given:
        def p = new GeoPoint(123.456, 789.012)
        byte[] bytes = new byte[32]

        when:
        p.toBytes(bytes, 4)
        def restored = new GeoPoint()
        restored.setByteValue(bytes, 4)

        then:
        p.lengthInBytes() == 16
        restored.getX() == p.getX()
        restored.getY() == p.getY()
        restored == p
    }

    def "Clone behavior"() {
        given:
        def p = new GeoPoint(10.0, 20.0)

        when:
        def cloned = (GeoPoint) p.clone()

        then:
        cloned !== p
        cloned == p
    }

    def "Tokenize edge cases"() {
        expect:
        GeoPoint.tokenize("a,b,c", ',' as char) == ["a", "b", "c"]
        GeoPoint.tokenize("(a,b),c", ',' as char) == ["(a,b)", "c"]
        GeoPoint.tokenize("[a,b],c", ',' as char) == ["[a,b]", "c"]
        GeoPoint.tokenize("<a,b>,c", ',' as char) == ["<a,b>", "c"]
        GeoPoint.tokenize('"a,b",c', ',' as char) == ['"a,b"', "c"]
        GeoPoint.tokenize('a\\,b,c', ',' as char) == ['a\\', "b", "c"]
        GeoPoint.remove("[test]", "[", "]") == "test"
        GeoPoint.removePara("(test)") == "test"
    }

    def "GeoPointType UserType operations"() {
        given:
        def type = new GeoPointType()
        def session = Mock(SharedSessionContractImplementor)
        def ps = Mock(PreparedStatement)

        expect:
        type.sqlTypes() == [Types.OTHER] as int[]
        type.returnedClass() == GeoPoint
        !type.isMutable()
        type.equals(null, null)
        !type.equals(new GeoPoint(), null)
        !type.equals(null, new GeoPoint())
        type.equals(new GeoPoint(1, 2), new GeoPoint(1, 2))
        type.hashCode(new GeoPoint(1, 2)) == new GeoPoint(1, 2).hashCode()
        type.disassemble(new GeoPoint(1, 2)) == new GeoPoint(1, 2)
        type.assemble(new GeoPoint(1, 2), null) == new GeoPoint(1, 2)
        type.replace(new GeoPoint(1, 2), null, null) == new GeoPoint(1, 2)
        type.deepCopy(null) == null

        when:
        def copy = (GeoPoint) type.deepCopy(new GeoPoint(3, 4))
        then:
        copy == new GeoPoint(3, 4)

        when:
        def rs = Mock(ResultSet)
        rs.getString("col") >> "(50.0,60.0)"
        def extracted = (GeoPoint) type.nullSafeGet(rs, ["col"] as String[], session, null)
        then:
        extracted == new GeoPoint(50.0, 60.0)

        when:
        rs.getString("col_null") >> null
        def extractedNull = type.nullSafeGet(rs, ["col_null"] as String[], session, null)
        then:
        extractedNull == null

        when:
        type.nullSafeGet(rs, ["col1", "col2"] as String[], session, null)
        then:
        thrown(IllegalArgumentException)

        when:
        type.nullSafeSet(ps, null, 1, session)
        then:
        1 * ps.setNull(1, _)

        when:
        type.nullSafeSet(ps, new GeoPoint(0, 0), 2, session)
        then:
        1 * ps.setNull(2, _)

        when:
        type.nullSafeSet(ps, new GeoPoint(10.5, 20.5), 3, session)
        then:
        1 * ps.setObject(3, "(10.5,20.5)", _)
    }
}

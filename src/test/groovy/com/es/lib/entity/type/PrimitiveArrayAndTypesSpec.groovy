package com.es.lib.entity.type

import com.es.lib.entity.type.array.IntegerPrimitiveArrayType
import com.es.lib.entity.type.array.LongPrimitiveArrayType
import com.es.lib.entity.type.array.set.DateSetType
import com.es.lib.entity.type.array.set.ShortSetType
import com.es.lib.entity.type.iface.DbTypes
import org.hibernate.engine.spi.SharedSessionContractImplementor
import spock.lang.Specification

import java.sql.Array
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Timestamp
import java.sql.Types

class PrimitiveArrayAndTypesSpec extends Specification {

    def "IntegerPrimitiveArrayType tests"() {
        given:
        def type = new IntegerPrimitiveArrayType()
        def session = Mock(SharedSessionContractImplementor)
        def ps = Mock(PreparedStatement)
        def conn = Mock(Connection)
        ps.getConnection() >> conn

        expect:
        type.sqlTypes() == [Types.ARRAY] as int[]
        type.returnedClass() == int[].class
        type.getDbType() == DbTypes.Primitive.INT
        type.isMutable()
        type.assemble("cached", null) == "cached"
        type.disassemble("cached") == "cached"
        type.replace("orig", "target", null) == "orig"
        type.copyObject(null, int[].class) == null

        when:
        int[] original = [1, 2, 3]
        int[] copied = (int[]) type.deepCopy(original)
        then:
        copied !== original
        copied == original

        when:
        def rs = Mock(ResultSet)
        def sqlArray = Mock(Array)
        sqlArray.getArray() >> ([10, 20] as Integer[])
        rs.getArray("col") >> sqlArray
        rs.wasNull() >> false
        int[] fromDb = (int[]) type.nullSafeGet(rs, ["col"] as String[], session, null)
        then:
        fromDb == [10, 20] as int[]

        when:
        def nullRs = Mock(ResultSet)
        nullRs.wasNull() >> true
        def nullFromDb = type.nullSafeGet(nullRs, ["col"] as String[], session, null)
        then:
        nullFromDb == null

        when:
        type.nullSafeSet(ps, null, 1, session)
        then:
        1 * ps.setNull(1, _)

        when:
        type.nullSafeSet(ps, new int[0], 1, session)
        then:
        1 * ps.setNull(1, _)

        when:
        int[] toSet = [5, 6]
        type.nullSafeSet(ps, toSet, 2, session)
        then:
        1 * conn.createArrayOf("int", _) >> sqlArray
        1 * ps.setArray(2, sqlArray)
    }

    def "LongPrimitiveArrayType tests"() {
        given:
        def type = new LongPrimitiveArrayType()
        def session = Mock(SharedSessionContractImplementor)
        def ps = Mock(PreparedStatement)
        def conn = Mock(Connection)
        ps.getConnection() >> conn

        expect:
        type.sqlTypes() == [Types.ARRAY] as int[]
        type.returnedClass() == long[].class
        type.getDbType() == DbTypes.Primitive.BIGINT
        type.copyObject(null, long[].class) == null

        when:
        long[] original = [100L, 200L]
        long[] copied = (long[]) type.deepCopy(original)
        then:
        copied !== original
        copied == original

        when:
        def rs = Mock(ResultSet)
        def sqlArray = Mock(Array)
        sqlArray.getArray() >> ([100L, 200L] as Long[])
        rs.getArray("col") >> sqlArray
        rs.wasNull() >> false
        long[] fromDb = (long[]) type.nullSafeGet(rs, ["col"] as String[], session, null)
        then:
        fromDb == [100L, 200L] as long[]

        when:
        def nullRs = Mock(ResultSet)
        nullRs.wasNull() >> true
        def nullFromDb = type.nullSafeGet(nullRs, ["col"] as String[], session, null)
        then:
        nullFromDb == null

        when:
        type.nullSafeSet(ps, null, 1, session)
        then:
        1 * ps.setNull(1, _)

        when:
        type.nullSafeSet(ps, new long[0], 1, session)
        then:
        1 * ps.setNull(1, _)

        when:
        long[] toSet = [500L, 600L]
        type.nullSafeSet(ps, toSet, 2, session)
        then:
        1 * conn.createArrayOf("bigint", _) >> sqlArray
        1 * ps.setArray(2, sqlArray)
    }

    def "ShortSetType and JsonType tests"() {
        given:
        def shortSetType = new ShortSetType()
        def jsonType = new JsonType()
        def session = Mock(SharedSessionContractImplementor)
        def ps = Mock(PreparedStatement)

        expect:
        shortSetType.getDbType() == DbTypes.Primitive.SMALLINT
        shortSetType.getItemClass() == Short.class
        shortSetType.sqlTypes() == [Types.ARRAY] as int[]
        shortSetType.returnedClass() == TreeSet.class
        shortSetType.isMutable()
        shortSetType.assemble("val", null) == "val"
        shortSetType.disassemble("val") == "val"
        shortSetType.replace("orig", "target", null) == "orig"

        jsonType.getDbType() == DbTypes.Json.JSON

        when:
        def set = new TreeSet<Short>([1 as Short, 2 as Short])
        def deepCopied = shortSetType.deepCopy(set)
        then:
        deepCopied == set
        deepCopied !== set

        when:
        shortSetType.nullSafeSet(ps, null, 1, session)
        then:
        1 * ps.setNull(1, _)
    }

    def "DateSetType tests"() {
        given:
        def type = new DateSetType()
        def session = Mock(SharedSessionContractImplementor)
        def ps = Mock(PreparedStatement)
        def conn = Mock(Connection)
        def sqlArray = Mock(Array)
        ps.getConnection() >> conn

        expect:
        type.getDbType() == DbTypes.Primitive.TIMESTAMPTZ
        type.getItemClass() == Date.class

        when:
        type.setObject(ps, null, 1)
        then:
        1 * ps.setNull(1, _)

        when:
        type.setObject(ps, new TreeSet<Date>(), 1)
        then:
        1 * ps.setNull(1, _)

        when:
        def date = new Date(1500000000000L)
        def dateSet = new TreeSet<Date>([date])
        type.setObject(ps, dateSet, 2)
        then:
        1 * conn.createArrayOf("timestamptz", _) >> sqlArray
        1 * ps.setArray(2, sqlArray)

        when:
        def rs = Mock(ResultSet)
        rs.getArray("col") >> sqlArray
        rs.wasNull() >> false
        sqlArray.getArray() >> ([new Timestamp(date.time)] as Timestamp[])
        def extracted = (TreeSet<Date>) type.getTypedArrayObject(rs, ["col"] as String[], TreeSet.class, Date.class)
        then:
        extracted.size() == 1
        extracted.first().time == date.time

        when:
        def nullRs = Mock(ResultSet)
        nullRs.wasNull() >> true
        def nullExtracted = (TreeSet<Date>) type.getTypedArrayObject(nullRs, ["col"] as String[], TreeSet.class, Date.class)
        then:
        nullExtracted.isEmpty()
    }

    static class SampleData {
        String name
    }

    def "IJsonType direct operations"() {
        given:
        def mapper = new com.fasterxml.jackson.databind.ObjectMapper()
        def ps = Mock(PreparedStatement)
        def jsonTypeImpl = new com.es.lib.entity.type.iface.IJsonType() {
            @Override DbTypes.Json getDbType() { DbTypes.Json.JSONB }
            @Override com.fasterxml.jackson.databind.ObjectMapper getMapper() { mapper }
        }
        def noCreateImpl = new com.es.lib.entity.type.iface.IJsonType() {
            @Override DbTypes.Json getDbType() { DbTypes.Json.JSON }
            @Override com.fasterxml.jackson.databind.ObjectMapper getMapper() { mapper }
            @Override boolean isCreateInstance() { false }
        }

        expect:
        jsonTypeImpl.isCreateInstance()

        when:
        def copied = (SampleData) jsonTypeImpl.copyObject(new SampleData(name: "test"), SampleData.class)
        then:
        copied.name == "test"

        when:
        jsonTypeImpl.setObject(ps, null, 1)
        then:
        1 * ps.setNull(1, Types.NULL)

        when:
        jsonTypeImpl.setObject(ps, new SampleData(name: "saved"), 2)
        then:
        1 * ps.setObject(2, _)

        when:
        def rsNull = Mock(ResultSet)
        rsNull.getObject("col") >> null
        def createdFromNull = jsonTypeImpl.getObject(rsNull, ["col"] as String[], SampleData.class)
        def nullWhenNoCreate = noCreateImpl.getObject(rsNull, ["col"] as String[], SampleData.class)

        then:
        createdFromNull instanceof SampleData
        nullWhenNoCreate == null

        when:
        def pgObj = new org.postgresql.util.PGobject()
        pgObj.setValue('{"name":"from_pg"}')
        def rsPg = Mock(ResultSet)
        rsPg.getObject("col") >> pgObj
        def fromPg = (SampleData) jsonTypeImpl.getObject(rsPg, ["col"] as String[], SampleData.class)

        then:
        fromPg.name == "from_pg"
    }
}

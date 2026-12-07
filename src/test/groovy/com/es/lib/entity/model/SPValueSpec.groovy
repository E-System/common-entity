package com.es.lib.entity.model

import com.es.lib.entity.result.KeyValue
import spock.lang.Specification

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 05.03.2018
 */
class SPValueSpec extends Specification {

    def "String"() {
        when:
        def item = new SPValue(ValueTypeCode.STRING, 'Hello')
        then:
        item.type == ValueTypeCode.STRING
        item.string == 'Hello'
        item.value == 'Hello'
        item.price == null
        item.numeric == null
        item.bool == null
        item.json == null
        item.property == null
    }

    def "Price"() {
        when:
        def item = new SPValue(ValueTypeCode.PRICE, '100')
        then:
        item.type == ValueTypeCode.PRICE
        item.string == null
        item.value == '100'
        item.price == '100'
        item.numeric == null
        item.bool == null
        item.json == null
        item.property == null
    }

    def "Price as Long"() {
        when:
        def item = new SPValue(ValueTypeCode.PRICE, '100')
        then:
        item.type == ValueTypeCode.PRICE
        item.string == null
        item.value == '100'
        item.price == '100'
        item.priceAsLong == 100L
        item.numeric == null
        item.bool == null
        item.json == null
        item.property == null
    }

    def "Numeric"() {
        when:
        def item = new SPValue(ValueTypeCode.NUMERIC, '100')
        then:
        item.type == ValueTypeCode.NUMERIC
        item.string == null
        item.value == '100'
        item.price == null
        item.numeric == 100
        item.bool == null
        item.json == null
        item.property == null
    }

    def "Boolean"() {
        when:
        def item = new SPValue(ValueTypeCode.BOOLEAN, 'true')
        then:
        item.type == ValueTypeCode.BOOLEAN
        item.string == null
        item.value == 'true'
        item.price == null
        item.numeric == null
        item.bool
        item.json == null
        item.property == null
    }

    def "Json"() {
        when:
        def item = new SPValue(ValueTypeCode.JSON, '{"asd":"asd"}')
        then:
        item.type == ValueTypeCode.JSON
        item.string == null
        item.value == '{\n  "asd" : "asd"\n}'
        item.price == null
        item.numeric == null
        item.bool == null
        item.json == '{"asd":"asd"}'
        item.property == null
    }

    def "Property with one row"() {
        when:
        def item = new SPValue(ValueTypeCode.PROPERTY, 'key=value')
        then:
        item.type == ValueTypeCode.PROPERTY
        item.string == null
        item.value == 'key=value'
        item.price == null
        item.numeric == null
        item.bool == null
        item.json == null
        item.property.size() == 1
        item.property[0].key == 'key'
        item.property[0].value == 'value'
    }

    def "Property with two row"() {
        when:
        def item = new SPValue(ValueTypeCode.PROPERTY, 'key1=value1\nkey2=value2')
        then:
        item.type == ValueTypeCode.PROPERTY
        item.string == null
        item.value == 'key1=value1\nkey2=value2'
        item.price == null
        item.numeric == null
        item.bool == null
        item.json == null
        item.property.size() == 2
        item.property[0].key == 'key1'
        item.property[0].value == 'value1'
        item.property[1].key == 'key2'
        item.property[1].value == 'value2'
    }

    def "Parse via TypedValue and getObject"() {
        expect:
        SPValue.parse(new TypedValue(ValueTypeCode.STRING, "hello")) == "hello"
        SPValue.parse(new TypedValue(ValueTypeCode.PRICE, "500")) == "500"
        SPValue.parse(new TypedValue(ValueTypeCode.NUMERIC, "12,5")) == 12.5d
        SPValue.parse(new TypedValue(ValueTypeCode.BOOLEAN, "true")) == true
        ((Map) SPValue.parse(new TypedValue(ValueTypeCode.JSON, '{"k":"v"}'))).k == "v"

        when:
        def item = new SPValue(ValueTypeCode.PRICE, null)
        then:
        item.priceAsLong == null
        item.getObject() == null
    }

    def "Setters, formatting and toString"() {
        given:
        def item = new SPValue(ValueTypeCode.STRING, "initial")

        when:
        item.string = "updated"
        then:
        item.getValue() == "updated"

        when:
        item.type = ValueTypeCode.PRICE
        item.price = "1500"
        then:
        item.getValue() == "1500"
        item.priceAsLong == 1500L

        when:
        item.type = ValueTypeCode.NUMERIC
        item.numeric = 250
        then:
        item.getValue() == "250"

        when:
        item.type = ValueTypeCode.BOOLEAN
        item.bool = false
        then:
        item.getValue() == "false"

        when:
        item.type = ValueTypeCode.JSON
        item.json = '{"a":1}'
        then:
        item.getValue().contains('"a" : 1')

        when:
        item.type = ValueTypeCode.PROPERTY
        item.property = [new KeyValue("p1", "v1"), new KeyValue("p2", "v2")]
        then:
        item.getValue() == "p1=v1\np2=v2"

        when: "format nulls"
        item.string = null
        item.price = null
        item.numeric = null
        item.bool = null
        item.json = null
        item.property = []

        then:
        item.getValue() == null
        item.toString().contains("type=PROPERTY")

        when: "invalid json format and parse"
        item.type = ValueTypeCode.JSON
        item.json = "not a json"
        then:
        item.getValue() == null
        item.getObject() == null

        when: "property with single part (no equals)"
        def propSingle = new SPValue(ValueTypeCode.PROPERTY, "singleKey")
        then:
        propSingle.property.size() == 1
        propSingle.property.first().key == "singleKey"
        propSingle.property.first().value == ""
    }
}

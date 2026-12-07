/*
 * Copyright (c) E-System LLC - All Rights Reserved
 * Unauthorized copying of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 *
 * Written by E-System team (https://ext-system.com), 2019
 */

package com.es.lib.entity.fieldset.json

import com.es.lib.entity.fieldset.IFieldSetOwner
import com.es.lib.entity.fieldset.code.FieldTypeCode
import com.es.lib.entity.fieldset.code.FieldViewCode
import com.es.lib.entity.fieldset.code.IFieldAttributes
import com.es.lib.entity.fieldset.json.field.JsonFieldMetadata
import com.es.lib.entity.fieldset.json.field.JsonFieldValue
import com.es.lib.entity.fieldset.json.field.JsonSelectorItem
import spock.lang.Specification

class JsonbTypeSpec extends Specification {

    def "Equals"() {
        setup:
        FieldSetValuesJson o1 = new FieldSetValuesJson()
        FieldSetValuesJson o2 = new FieldSetValuesJson()
        FieldSetValuesJson o3 = new FieldSetValuesJson()
        FieldSetValuesJson o4 = new FieldSetValuesJson()
        FieldSetValuesJson o5 = new FieldSetValuesJson()
        FieldSetValuesJson o6 = new FieldSetValuesJson()
        JsonFieldMetadata f = new JsonFieldMetadata(FieldTypeCode.TEXT, "1", "1", Arrays.asList(new JsonFieldValue("1", "1", "1"), new JsonFieldValue("1", "1", "1")))
        o3.put("1", f)
        o4.put("1", f)
        JsonFieldMetadata f1 = new JsonFieldMetadata(FieldTypeCode.TEXT, "2", "2", Arrays.asList(new JsonFieldValue("1", "1", "1"), new JsonFieldValue("1", "1", "1")))
        JsonFieldMetadata f2 = new JsonFieldMetadata(FieldTypeCode.TEXT, "2", "2", Arrays.asList(new JsonFieldValue("1", "1", "1"), new JsonFieldValue("1", "1", "1")))
        o5.put("2", f1)
        o6.put("2", f2)
        expect:
        o1 == o2 && o3 == o4 && o5 == o6
    }

    def "JsonFieldMetadata and JsonFieldValue operations"() {
        given:
        def metaEmpty = new JsonFieldMetadata()
        def meta3 = new JsonFieldMetadata(FieldTypeCode.TEXT, "code1", "Title 1")
        def v1 = new JsonFieldValue("val1")
        def v2 = new JsonFieldValue("val2", "title2")
        def v3 = new JsonFieldValue("val3", "title3", "dd.MM.yyyy")

        expect:
        metaEmpty.isEmpty()
        metaEmpty.singleValue != null
        metaEmpty.singleValue.value == null

        when:
        metaEmpty.setSingleValue(v1)
        then:
        !metaEmpty.isEmpty()
        metaEmpty.singleValue == v1

        when:
        metaEmpty.setSingleValue(v2)
        then:
        metaEmpty.singleValue == v2

        when:
        v3.format = "yyyy-MM-dd"
        then:
        v3.format == "yyyy-MM-dd"
        v3 == new JsonFieldValue("val3", "title3", "yyyy-MM-dd")
        v3.hashCode() == new JsonFieldValue("val3", "title3", "yyyy-MM-dd").hashCode()
        v3 != v2
        v3 != null
        v3.toString().contains("val3")
        meta3.toString().contains("code1")
        meta3.hashCode() != 0
        meta3 != new Object()
    }

    def "JsonSelectorItem and SelectorItemsJson"() {
        given:
        def item1 = new JsonSelectorItem()
        item1.setSorting(10)
        item1.setValue("val1")
        item1.setTitle("Beta")

        def item2 = new JsonSelectorItem("val2", "Alpha")
        def item3 = new JsonSelectorItem(10, "val3", "Alpha")

        expect:
        item1.compareTo(item2) > 0
        item3.compareTo(item1) < 0
        item1.toString().contains("Beta")

        when:
        def selectorList = new SelectorItemsJson()
        selectorList.add(item1)
        selectorList.add(item2)

        then:
        selectorList.size() == 2
        new SelectorItemsJsonUserType().returnedClass() == SelectorItemsJson
        new FieldSetValuesJsonUserType().returnedClass() == FieldSetValuesJson
    }

    def "FieldTypeCode comprehensive tests"() {
        expect:
        FieldTypeCode.TEXT.isAnySymbol()
        FieldTypeCode.TEXT.getAvailableView() == [FieldViewCode.Text.Single, FieldViewCode.Text.Many]

        FieldTypeCode.NUMBER.isNumberSymbol()
        !FieldTypeCode.NUMBER.isSum()

        FieldTypeCode.SUM.isSum()
        FieldTypeCode.SUM.isNumberSymbol()

        FieldTypeCode.SELECTOR_SINGLE.isSelector()
        FieldTypeCode.SELECTOR_SINGLE.getAvailableView() == [FieldViewCode.Selector.Holistic, FieldViewCode.Selector.Separate]
        !FieldTypeCode.SELECTOR_SINGLE.isManyAvailable()

        FieldTypeCode.SELECTOR_MANY.isSelector()
        FieldTypeCode.SELECTOR_MANY.isManyAvailable()
        FieldTypeCode.SELECTOR_MANY.getAvailableView() == [FieldViewCode.Selector.Holistic, FieldViewCode.Selector.Separate, FieldViewCode.Selector.Menu]

        FieldTypeCode.DATE.isDate()
        FieldTypeCode.ADDRESS.isAddress()
        FieldTypeCode.HIDDEN.isHidden()

        !FieldTypeCode.TEXT.isUserType()
        !FieldTypeCode.TEXT.isFile()
        FieldTypeCode.TEXT.isDefaultValueAvailable()
    }

    def "IFieldSetOwner default methods"() {
        given:
        def selector = new SelectorItemsJson()
        selector.add(new JsonSelectorItem("v1", "t1"))
        Map<String, String> attrs = [:]

        def owner = new IFieldSetOwner() {
            FieldTypeCode type = FieldTypeCode.DATE
            @Override String getCode() { "f_code" }
            @Override Long getOwnerId() { 1L }
            @Override int getSorting() { 0 }
            @Override String getName() { "f_name" }
            @Override void setName(String name) {}
            @Override FieldTypeCode getFieldType() { type }
            @Override void setFieldType(FieldTypeCode fieldTypeCode) { type = fieldTypeCode }
            @Override SelectorItemsJson getSelector() { selector }
            @Override String getSelectorRequest() { null }
            @Override Map<String, String> getAttributes() { attrs }
            @Override void setAttributes(Map<String, String> attributes) { attrs = attributes }
        }

        expect:
        owner.getSectionCode() == null
        owner.isVisible()
        owner.getDateFormat().toPattern() == JsonFieldMetadata.CALENDAR_DATE_PATTERN
        owner.getSelectorValues().size() == 1
        owner.getSelectorValues().first().value == "v1"

        when:
        attrs[IFieldAttributes.FORMAT] = "yyyy/MM/dd"
        attrs[IFieldAttributes.VISIBLE] = "false"
        then:
        !owner.isVisible()
        owner.getDateFormat().toPattern() == "yyyy/MM/dd"

        when:
        owner.fieldType = FieldTypeCode.TEXT
        then:
        owner.getDateFormat() == null
    }
}

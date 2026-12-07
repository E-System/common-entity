package com.es.lib.entity.localization

import spock.lang.Specification

import java.util.function.Supplier

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 23.10.2017
 */
class LocalizedJsonSpec extends Specification {

    def "GetValue"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': 'V_EN']
        then:
        loc.getValue('title', null) == null
        loc.getValue('title', 'ru_RU') == 'V_RU'
    }

    def "GetValue with supplier"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': 'V_EN']
        then:
        loc.getValue('title', null, new Supplier<String>() {
            @Override
            String get() {
                return 'V_SUPPLIER'
            }
        }) == 'V_SUPPLIER'
        loc.getValue('title', 'ru_RU') == 'V_RU'
    }

    def "SetValue"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': 'V_EN']
        loc.setValue('title', 'ru_RU', 'V_RU_NEW')
        loc.setValue('title1', 'ru_RU', 'V_RU_NEW')
        then:
        loc.getValue('title', 'ru_RU') == 'V_RU_NEW'
        loc.getValue('title1', 'ru_RU') == 'V_RU_NEW'
        loc.getValue('title', 'en_US') == 'V_EN'

    }

    def "CleanEmpty"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': 'V_EN']
        loc['title1'] = [:]
        loc['title2'] = ['ru_RU': null]
        loc.cleanEmpty()
        then:
        loc.getValue('title', null) == null
        loc.getValue('title', 'ru_RU') == 'V_RU'
        loc.getValue('title', 'en_US') == 'V_EN'
        !loc.containsKey('title1')
        !loc.containsKey('title2')
    }

    def "Put if absent"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': 'V_EN']
        loc.putIfAbsent(['title', 'content'])
        then:
        loc.getValue('title', 'ru_RU') == 'V_RU'
        loc.getValue('title', 'en_US') == 'V_EN'
        loc.getValue('content', 'en_US') == null
    }

    def "Put if absent with initial empty"() {
        when:
        def loc = new LocalizedJson()
        loc.putIfAbsent(['title', 'content'])
        then:
        loc.containsKey('title')
        loc.containsKey('content')
        loc.getValue('title', 'ru_RU') == null
        loc.getValue('title', 'en_US') == null
        loc.getValue('content', 'en_US') == null
    }

    def "IsAnyAvailable not available"() {
        when:
        def loc = new LocalizedJson()
        loc.putIfAbsent(['title', 'content'])
        then:
        !loc.isAnyAvailable('title')
    }

    def "IsAnyAvailable available"() {
        when:
        def loc = new LocalizedJson()
        loc['title'] = ['ru_RU': 'V_RU', 'en_US': null]
        then:
        loc.isAnyAvailable('title')
    }

    def "Constructors and edge cases"() {
        given:
        def l1 = new LocalizedJson(10)
        def l2 = new LocalizedJson(10, 0.75f)
        def l3 = new LocalizedJson(["title", "desc"])
        def l4 = new LocalizedJson(["title"], ["ru_RU", "en_US"])
        def l5 = new LocalizedJson(l4)

        expect:
        l1.isEmpty()
        l2.isEmpty()
        l3.containsKey("title")
        l4.containsKey("title")
        l4.getValue("title", "ru_RU") == null
        l5.containsKey("title")

        when:
        l4.cleanEmpty()
        then:
        l4.isEmpty()

        when:
        def mixed = new LocalizedJson()
        mixed['f1'] = null
        mixed['f2'] = ['ru': 'ruVal', 'en': null]
        mixed.cleanEmpty()
        then:
        !mixed.containsKey('f1')
        mixed.containsKey('f2')
        mixed['f2']['ru'] == 'ruVal'
        !mixed['f2'].containsKey('en')

        when:
        mixed.putIfAbsent(null)
        then:
        noExceptionThrown()
        !mixed.isAnyAvailable("non_existent")

        when:
        def userType = new LocalizedJsonUserType()
        then:
        userType.returnedClass() == LocalizedJson
    }

    def "ILocalizedAttributes tests"() {
        given:
        Map<String, String> attrs = ["name": "Default Name"]
        def loc = new LocalizedJson()
        loc.setValue(ILocalizedAttributes.ATTRIBUTES_PREFIX + "name", "ru", "Имя")

        def owner = new ILocalizedAttributes() {
            LocalizedJson jsonLoc = loc
            @Override LocalizedJson getLocalization() { jsonLoc }
            @Override Map<String, String> getAttributes() { attrs }
            @Override void setAttributes(Map<String, String> attributes) { attrs = attributes }
        }

        expect:
        owner.getAttributesValue("name", "ru") == "Имя"
        owner.getAttributesValue("name", "en") == "Default Name"

        when:
        owner.jsonLoc = null
        then:
        owner.getAttributesValue("name", "ru") == "Default Name"
    }
}

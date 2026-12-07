package com.es.lib.entity.iface.audit

import com.es.lib.entity.iface.audit.event.AuditEvent
import spock.lang.Specification

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 29.03.2018
 */
class IAuditActionCodeSpec extends Specification {

    def "Filed name equals values"() {
        expect:
        IAuditActionCode.class.getField(value).get(null) == value
        where:
        value << [IAuditActionCode.INSERT,
                  IAuditActionCode.UPDATE,
                  IAuditActionCode.DELETE,
                  IAuditActionCode.LOGIN_SUCCESS,
                  IAuditActionCode.LOGIN_ERROR,
                  IAuditActionCode.LOGOUT,
                  IAuditActionCode.CHANGE_PASSWORD,
                  IAuditActionCode.CHANGE_PERMISSION
        ]
    }

    def "AuditEvent constructors and properties"() {
        given:
        def e1 = new AuditEvent()
        def e2 = new AuditEvent("admin", "LOGIN", "Success")
        def e3 = new AuditEvent("LOGOUT", "Manual logout")

        expect:
        e1.initiator == null
        e1.action == null
        e1.comment == null

        e2.initiator == "admin"
        e2.action == "LOGIN"
        e2.comment == "Success"
        e2.toString().contains("action=LOGIN")

        e3.initiator == null
        e3.action == "LOGOUT"
        e3.comment == "Manual logout"
    }
}

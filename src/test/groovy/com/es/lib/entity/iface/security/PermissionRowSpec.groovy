package com.es.lib.entity.iface.security

import com.es.lib.entity.iface.security.code.ISecurityAction
import spock.lang.Specification

/**
 * @author Zuzoev Dmitry - zuzoev.d@ext-system.com
 * @since 23.11.2017
 */
class PermissionRowSpec extends Specification {

    def "Equals with all fields"() {
        expect:
        pr1 != pr2
        where:
        pr1                              | pr2
        new PermissionRow(1, "T1", "A1") | new PermissionRow(1, "T2", "A2")
        new PermissionRow(1, "T1", "A")  | new PermissionRow(1, "T2", "A")
        new PermissionRow(1, "T", "A")   | new PermissionRow(2, "T", "A")
    }

    def "Equals same"() {
        expect:
        pr1 == pr2
        where:
        pr1                            | pr2
        new PermissionRow(1, "T", "A") | new PermissionRow(1, "T", "A")
    }

    def "Constructors and getKey"() {
        given:
        def pr = new PermissionRow(1, "Target", "Action")
        def copy = new PermissionRow(pr)
        def empty = new PermissionRow()

        expect:
        copy == pr
        copy.key == ISecurityAction.join("Target", "Action")
        empty.idRole == null
        empty.target == null
        empty.action == null
    }
}
